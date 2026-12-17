package com.ufcirj.shop.domain.order.item;

import java.util.UUID;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.product.Product;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class OrderItem {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  @ManyToOne
  private Product product;
  private int quantity;
  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "subtotal"))
  private Money subtotal;

  protected OrderItem() {
  }

  private OrderItem(Product product, int quantity, Money subtotal) {
    this.product = product;
    this.quantity = quantity;
    this.subtotal = subtotal;
  }

  public static OrderItem of(CartItem item) {
    return new OrderItem(item.getProduct(), item.getQuantity(), item.getSubtotal());
  }

  public UUID getId() {
    return id;
  }

  public Product getProduct() {
    return product;
  }

  public int getQuantity() {
    return quantity;
  }

  public Money getSubtotal() {
    return subtotal;
  }
}
