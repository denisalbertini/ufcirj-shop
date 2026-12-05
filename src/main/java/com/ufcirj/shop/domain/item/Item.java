package com.ufcirj.shop.domain.item;

import java.util.Objects;
import org.springframework.http.HttpStatus;
import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.product.Product;
import com.ufcirj.shop.exception.HttpException;

public class Item {
  private int quantity;
  private Product product;

  protected Item() {
  }

  private Item(int quantity, Product product) {
    this.quantity = quantity;
    this.product = product;
  }

  public static Item of(int quantity, Product product) {
    if (quantity <= 0) {
      throw new HttpException(HttpStatus.BAD_REQUEST, ItemMessages.INVALID_QUANTITY);
    }

    int productStock = product.getStock();

    if (quantity > productStock) {
      quantity = productStock;
    }

    if (quantity > 10) {
      quantity = 10;
    }

    return new Item(quantity, product);
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }

  public Product getProduct() {
    return product;
  }

  public Money getSubtotal() {
    Money promotionalPrice = product.getPromotionalPrice();

    Money productSalePrice = promotionalPrice != null ? promotionalPrice : product.getPrice();

    Money subtotal = Money.of(productSalePrice.getAmountInCents() * quantity);

    return subtotal;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }

    if (!(obj instanceof Item item)) {
      return false;
    }

    if (product.getId().equals(item.getProduct().getId())) {
      return true;
    }

    return false;
  }

  @Override
  public int hashCode() {
    return Objects.hash(product.getId());
  }
}
