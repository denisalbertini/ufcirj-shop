package com.ufcirj.shop.domain.order;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ufcirj.shop.domain.cart.Cart;
import com.ufcirj.shop.domain.cart.CartRepository;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.order.item.OrderItem;
import com.ufcirj.shop.domain.product.Product;
import com.ufcirj.shop.domain.product.ProductRepository;
import com.ufcirj.shop.domain.user.User;
import com.ufcirj.shop.domain.user.UserConstants;
import com.ufcirj.shop.domain.user.UserMessages;
import com.ufcirj.shop.domain.user.UserRepository;
import com.ufcirj.shop.exception.HttpException;
import com.ufcirj.shop.session.Session;

@Service
public class OrderService {
  private final Session session;
  private final UserRepository userRepository;
  private final CartRepository cartRepository;
  private final ProductRepository productRepository;
  private final OrderRepository orderRepository;

  public OrderService(
      Session session,
      UserRepository userRepository,
      CartRepository cartRepository,
      ProductRepository productRepository,
      OrderRepository orderRepository
  ) {
    this.session = session;
    this.userRepository = userRepository;
    this.cartRepository = cartRepository;
    this.productRepository = productRepository;
    this.orderRepository = orderRepository;
  }

  @Transactional
  public UUID registerOrder() {
    Object rawUserId = session.getAttribute(UserConstants.SESSION_KEY);

    if (!(rawUserId instanceof String userIdString)) {
      throw new HttpException(HttpStatus.UNAUTHORIZED, UserMessages.NO_USER_LOGGED_IN);
    }

    Cart cart = cartRepository.get();

    if (cart.isEmpty()) {
      throw new HttpException(HttpStatus.BAD_REQUEST, OrderMessages.CART_IS_EMPTY);
    }

    UUID userId = UUID.fromString(userIdString);
    User user = userRepository.getReferenceById(userId);
    Money total = cart.getTotal();

    if (user.getBalance().getAmount().compareTo(total.getAmount()) == -1) {
      throw new HttpException(HttpStatus.BAD_REQUEST, OrderMessages.INSUFFICIENT_BALANCE);
    }

    LinkedHashSet<CartItem> items = cart.getItems();

    boolean itemWasRemoved = false;
    boolean itemWasAltered = false;

    for (CartItem item : items) {
      Product itemProduct = item.getProduct();
      UUID productId = itemProduct.getId();
      int itemProductStock = itemProduct.getStock();

      Product persistedProduct = productRepository.getReferenceById(productId);
      int actualProductStock = persistedProduct.getStock();

      if (actualProductStock == 0) {
        cart.remove(item);
        itemWasRemoved = true;
      } else if (actualProductStock < itemProductStock) {
        cart.alter(productId, actualProductStock);
        itemWasAltered = true;
      }
    }

    List<String> errors = new ArrayList<>();

    if (itemWasRemoved) {
      errors.add(OrderMessages.ITEM_WAS_REMOVED);
    }

    if (itemWasAltered) {
      errors.add(OrderMessages.ITEM_WAS_ALTERED);
    }

    if (!errors.isEmpty()) {
      cartRepository.save(cart);

      throw new HttpException(HttpStatus.BAD_REQUEST, errors.toArray(String[]::new));
    }

    userRepository.debitBalanceById(userId, total.getAmount());

    Order order = Order.of(user, cart);

    for (CartItem cartItem : items) {
      UUID productId = cartItem.getProduct().getId();
      int quantity = cartItem.getQuantity();

      productRepository.subtractStockById(productId, quantity);
      productRepository.incrementTotalUnitsSold(productId, quantity);

      OrderItem orderItem = OrderItem.of(cartItem);

      order.add(orderItem);
    }

    Order savedOrder = orderRepository.save(order);

    cart.empty();
    cartRepository.save(cart);

    return savedOrder.getId();
  }

  public Order getOrderById(UUID id) {
    return orderRepository.getReferenceById(id);
  }

  public Page<Order> getOrderPageForUser(int pageNumber, int pageSize) {
    Object rawUserId = session.getAttribute(UserConstants.SESSION_KEY);

    if (!(rawUserId instanceof String userIdString)) {
      throw new HttpException(HttpStatus.UNAUTHORIZED, UserMessages.NO_USER_LOGGED_IN);
    }

    UUID userId = UUID.fromString(userIdString);
    Pageable pageable = PageRequest.of(pageNumber, pageSize);

    return orderRepository.findByUserId(userId, pageable);
  }
}
