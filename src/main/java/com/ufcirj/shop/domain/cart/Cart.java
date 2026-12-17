package com.ufcirj.shop.domain.cart;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.UUID;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.money.Money;

public class Cart {
  private LinkedHashSet<CartItem> items;

  protected Cart() {
  }

  private Cart(LinkedHashSet<CartItem> items) {
    this.items = items;
  }

  public static Cart of(LinkedHashSet<CartItem> items) {
    return new Cart(items);
  }

  public LinkedHashSet<CartItem> getItems() {
    return items;
  }

  public int getSize() {
    return items.size();
  }

  public Money getTotal() {
    Money total = Money.of(BigDecimal.ZERO);

    for (CartItem item : items) {
      Money subtotal = item.getSubtotal();

      total.add(subtotal);
    }

    return total;
  }

  public boolean isEmpty() {
    return items.isEmpty();
  }

  public void add(CartItem item) {
    boolean added = items.add(item);

    if (!added) {
      items
        .stream()
        .filter(i -> i.getProduct().getId().equals(item.getProduct().getId()))
        .findAny()
        .ifPresent(i -> i.setQuantity(i.getQuantity() + item.getQuantity()));
    }
  }

  public void alter(UUID productId, int quantity) {
    items
      .stream()
      .filter(item -> item.getProduct().getId().equals(productId))
      .findAny()
      .ifPresent(item -> item.setQuantity(quantity));
  }

  public void remove(CartItem item) {
    items.remove(item);
  }

  public void empty() {
    items.clear();
  }
}
