package com.ufcirj.shop.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import com.ufcirj.shop.domain.cart.Cart;
import com.ufcirj.shop.domain.cart.CartMessages;
import com.ufcirj.shop.domain.cart.CartService;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.cart.item.CartItemToAdd;
import com.ufcirj.shop.domain.cart.item.CartItemToAlter;
import com.ufcirj.shop.exception.HttpException;

@SpringBootTest
@Testcontainers
@Sql(scripts = "/sql/product_test_data.sql", executionPhase = ExecutionPhase.BEFORE_TEST_CLASS)
public class CartServiceIntegrationTest {
  @Container
  @ServiceConnection
  private static final PostgreSQLContainer postgres =
      new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));
  @Container
  @ServiceConnection
  @SuppressWarnings("resource")
  private static final GenericContainer<?> redis =
      new GenericContainer<>(DockerImageName.parse("redis:8.12-alpine")).withExposedPorts(6379);
  @Autowired
  private RedisConnectionFactory redisConnectionFactory;
  @Autowired
  private CartService cartService;

  @BeforeEach
  void cleanUpBetweenTests() {
    redisConnectionFactory.getConnection().serverCommands().flushAll();
  }

  @Test
  void itShouldGetTheCart() {
    Cart cart = cartService.getCart();

    assertNotNull(cart);
  }

  @Test
  void itShouldGetTheCartSize() {
    int size = cartService.getCartSize();

    assertEquals(0, size);
  }

  @Test
  void itShouldThrowWhenTryingToAddAnItemWithNoStock() {
    UUID id = UUID.fromString("ecfe344b-1437-4774-a4b5-580a2dc4ae7d");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);

    HttpException e = assertThrows(HttpException.class, () -> cartService.addItem(itemToAdd));

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(CartMessages.INVALID_PRODUCT), e.getErrors());
  }

  @Test
  void itShouldAddValidItem() {
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);

    cartService.addItem(itemToAdd);
    CartItem item = cartService.getCart().getItems().getFirst();
    UUID productId = item.getProduct().getId();
    int itemQuantity = item.getQuantity();

    assertEquals(1, cartService.getCartSize());
    assertEquals(id, productId);
    assertEquals(quantity, itemQuantity);
  }

  @Test
  void itShouldIncrementItemQuantityWhenAddingAnItemThatIsAlreadyAdded() {
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);
    cartService.addItem(itemToAdd);

    cartService.addItem(itemToAdd);
    int newQuantity = cartService.getCart().getItems().getFirst().getQuantity();

    assertEquals(2, newQuantity);
  }

  @Test
  void itShouldAlterAnItem() {
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);
    cartService.addItem(itemToAdd);
    int newQuantity = 2;
    CartItemToAlter itemToAlter = new CartItemToAlter(id, newQuantity);

    cartService.alterItem(itemToAlter);
    CartItem item = cartService.getCart().getItems().getFirst();
    UUID productId = item.getProduct().getId();
    int itemQuantity = item.getQuantity();

    assertEquals(id, productId);
    assertEquals(newQuantity, itemQuantity);
  }

  @Test
  void itShouldRemoveAnItem() {
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);
    cartService.addItem(itemToAdd);

    cartService.removeItem(id);

    assertEquals(0, cartService.getCartSize());
  }
}
