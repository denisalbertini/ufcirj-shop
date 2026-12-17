package com.ufcirj.shop.domain.order;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.ufcirj.shop.domain.cart.Cart;
import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.order.item.OrderItem;
import com.ufcirj.shop.domain.user.User;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "\"order\"")
public class Order {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private long orderNumber;
  private LocalDateTime date;
  @ManyToOne
  private User user;
  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name = "order_id", nullable = false)
  private List<OrderItem> items;
  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "total"))
  private Money total;

  protected Order() {
  }

  private Order(long orderNumber, LocalDateTime date, User user, List<OrderItem> items, Money total) {
    this.orderNumber = orderNumber;
    this.date = date;
    this.user = user;
    this.items = items;
    this.total = total;
  }

  public static Order of(User user, Cart cart) {
    long orderNumber = Instant.now().toEpochMilli();
    LocalDateTime date = LocalDateTime.now();
    List<OrderItem> items = new ArrayList<>();
    Money total = cart.getTotal();

    return new Order(orderNumber, date, user, items, total);
  }

  public UUID getId() {
    return id;
  }

  public long getOrderNumber() {
    return orderNumber;
  }

  public LocalDateTime getDate() {
    return date;
  }

  public User getUser() {
    return user;
  }

  public List<OrderItem> getItems() {
    return items;
  }

  public Money getTotal() {
    return total;
  }

  public void add(OrderItem item) {
    items.add(item);
  }
}
