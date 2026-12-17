package com.ufcirj.shop.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import com.redis.testcontainers.RedisContainer;
import com.ufcirj.shop.domain.cart.Cart;
import com.ufcirj.shop.domain.cart.CartRepository;
import com.ufcirj.shop.domain.cart.CartService;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.cart.item.CartItemToAdd;
import com.ufcirj.shop.domain.order.Order;
import com.ufcirj.shop.domain.order.OrderMessages;
import com.ufcirj.shop.domain.order.OrderService;
import com.ufcirj.shop.domain.order.item.OrderItem;
import com.ufcirj.shop.domain.product.Product;
import com.ufcirj.shop.domain.product.ProductRepository;
import com.ufcirj.shop.domain.product.ProductService;
import com.ufcirj.shop.domain.user.User;
import com.ufcirj.shop.domain.user.UserMessages;
import com.ufcirj.shop.domain.user.UserService;
import com.ufcirj.shop.exception.HttpException;

@SpringBootTest
@Testcontainers
@Sql(
    scripts = {"/sql/user_test_data.sql", "/sql/product_test_data.sql", "/sql/order_test_data.sql"},
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
public class OrderServiceIntegrationTest {
  @Container
  @ServiceConnection
  private static final PostgreSQLContainer postgres =
      new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));
  @Container
  @ServiceConnection
  @SuppressWarnings("resource")
  private static final RedisContainer redis =
      new RedisContainer(DockerImageName.parse("redis:8.12-alpine")).withExposedPorts(6379);
  @Autowired
  private RedisConnectionFactory redisConnectionFactory;
  @Autowired
  private OrderService orderService;
  @Autowired
  private UserService userService;
  @Autowired
  private CartService cartService;
  @Autowired
  private ProductService productService;
  @Autowired
  private CartRepository cartRepository;
  @Autowired
  private ProductRepository productRepository;

  @BeforeEach
  void cleanUpBetweenTests() {
    redisConnectionFactory.getConnection().serverCommands().flushAll();
  }

  @Test
  void itShouldThrowWhenAnOrderIsPlacedWithNoLogin() {
    HttpException e = assertThrows(HttpException.class, () -> orderService.registerOrder());

    assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
    assertEquals(List.of(UserMessages.NO_USER_LOGGED_IN), e.getErrors());
  }

  @Test
  void itShouldThrowWhenAnOrderIsPlacedOnAnEmptyCart() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);

    HttpException e = assertThrows(HttpException.class, () -> orderService.registerOrder());

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(OrderMessages.CART_IS_EMPTY), e.getErrors());
  }

  @Test
  void itShouldThrowWhenAnOrderIsPlacedAndTheUserHasInsufficientBalance() {
    String registration = "2222222GSIS";
    String password = "employee";
    userService.login(registration, password);
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);
    cartService.addItem(itemToAdd);

    HttpException e = assertThrows(HttpException.class, () -> orderService.registerOrder());

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(OrderMessages.INSUFFICIENT_BALANCE), e.getErrors());
  }

  @Test
  void itShouldThrowIfAnItemIsRemovedDueToItBeingOutOfStock() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);
    UUID id = UUID.fromString("ecfe344b-1437-4774-a4b5-580a2dc4ae7d");
    Product product = productService.getProductById(id);
    int quantity = 1;
    CartItem cartItem = CartItem.of(quantity, product);
    LinkedHashSet<CartItem> cartItems = new LinkedHashSet<>();
    cartItems.add(cartItem);
    Cart cart = Cart.of(cartItems);
    cartRepository.save(cart);

    HttpException e = assertThrows(HttpException.class, () -> orderService.registerOrder());

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(OrderMessages.ITEM_WAS_REMOVED), e.getErrors());
  }

  @Test
  @Transactional
  void itShouldThrowIfAnItemIsAlteredDueToInsufficientStock() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);
    UUID id = UUID.fromString("f5441968-58c0-41d8-a1ae-fff78c5a94b7");
    Product product = productService.getProductById(id);
    int quantity = 5;
    CartItem cartItem = CartItem.of(quantity, product);
    LinkedHashSet<CartItem> cartItems = new LinkedHashSet<>();
    cartItems.add(cartItem);
    Cart cart = Cart.of(cartItems);
    cartRepository.save(cart);
    productRepository.subtractStockById(id, 1);

    HttpException e = assertThrows(HttpException.class, () -> orderService.registerOrder());

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(OrderMessages.ITEM_WAS_ALTERED), e.getErrors());
  }

  @Test
  @Transactional
  void itShouldRegisterAnOrder() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);
    UUID product1Id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    int item1Quantity = 1;
    CartItemToAdd item1ToAdd = new CartItemToAdd(product1Id, item1Quantity);
    cartService.addItem(item1ToAdd);
    UUID product2Id = UUID.fromString("f5441968-58c0-41d8-a1ae-fff78c5a94b7");
    int item2Quantity = 1;
    CartItemToAdd item2ToAdd = new CartItemToAdd(product2Id, item2Quantity);
    cartService.addItem(item2ToAdd);

    UUID orderId = orderService.registerOrder();
    User user = userService.getActiveUser();
    BigDecimal amount = user.getBalance().getAmount();
    Product product1 = productRepository.getReferenceById(product1Id);
    Product product2 = productRepository.getReferenceById(product2Id);
    Order order = orderService.getOrderById(orderId);
    OrderItem orderItem1 = order.getItems().getFirst();
    OrderItem orderItem2 = order.getItems().getLast();

    assertEquals(BigDecimal.valueOf(999885.29), amount);
    assertEquals(119, product1.getStock());
    assertEquals(451, product1.getTotalUnitsSold());
    assertEquals(4, product2.getStock());
    assertEquals(211, product2.getTotalUnitsSold());
    assertEquals(product1Id, orderItem1.getProduct().getId());
    assertEquals(item1Quantity, orderItem1.getQuantity());
    assertEquals(product2Id, orderItem2.getProduct().getId());
    assertEquals(item2Quantity, orderItem2.getQuantity());
  }

  @Test
  void itShouldThrowWhenTryingToRetrieveAOrderPageWithNoLogin() {
    HttpException e =
        assertThrows(HttpException.class, () -> orderService.getOrderPageForUser(0, 1));

    assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
    assertEquals(List.of(UserMessages.NO_USER_LOGGED_IN), e.getErrors());
  }

  @Test
  void itShouldReturnTheFirstOrderPage() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);

    Page<Order> page = orderService.getOrderPageForUser(0, 1);

    assertEquals(0, page.getNumber());
    assertEquals(2, page.getTotalPages());
    assertEquals(true, page.hasNext());
    assertEquals(false, page.hasPrevious());
  }

  @Test
  void itShouldReturnTheSecondOrderPage() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);

    Page<Order> page = orderService.getOrderPageForUser(1, 1);

    assertEquals(1, page.getNumber());
    assertEquals(2, page.getTotalPages());
    assertEquals(false, page.hasNext());
    assertEquals(true, page.hasPrevious());
  }
}
