package com.ufcirj.shop.domain.cart;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.UUID;
import com.ufcirj.shop.domain.item.Item;
import com.ufcirj.shop.domain.money.Money;

public class Cart {
  private LinkedHashSet<Item> items;

  protected Cart() {
  }

  private Cart(LinkedHashSet<Item> items) {
    this.items = items;
  }

  public static Cart of(LinkedHashSet<Item> items) {
    return new Cart(items);
  }

  public LinkedHashSet<Item> getItems() {
    return items;
  }

  public int getSize() {
    return items.size();
  }

  public Money getTotal() {
    Money total = Money.of(BigDecimal.ZERO);
    Iterator<Item> iterator = items.iterator();

    while (iterator.hasNext()) {
      total.add(iterator.next().getSubtotal());
    }

    return total;
  }

  public void add(Item item) {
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

  public void remove(Item item) {
    items.remove(item);
  }

  public void empty() {
    items.clear();
  }
}
