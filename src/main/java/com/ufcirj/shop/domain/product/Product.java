package com.ufcirj.shop.domain.product;

import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.promotion.Promotion;
import com.ufcirj.shop.domain.semester.Semester;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
public class Product {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private String name;
  private String imageUrl;
  private int stock;
  private int totalUnitsSold;
  private Semester release;
  private Money price;
  @ManyToOne
  private Promotion promotion;

  protected Product() {
  }

  private Product(String name, String imageUrl, int stock, Semester release, Money price) {
    this.name = name;
    this.imageUrl = imageUrl;
    this.stock = stock;
    this.release = release;
    this.price = price;

    this.totalUnitsSold = 0;
    this.promotion = null;
  }

  public static Product of(String name, String imageUrl, int stock, Semester release, Money price) {
    return new Product(name, imageUrl, stock, release, price);
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getImageUrl() {
    return this.imageUrl;
  }

  public int getStock() {
    return stock;
  }

  public int getTotalUnitsSold() {
    return totalUnitsSold;
  }

  public Semester getRelease() {
    return release;
  }

  public Money getPrice() {
    return price;
  }

  public Promotion getPromotion() {
    return promotion;
  }

  public void setPromotion(Promotion promotion) {
    this.promotion = promotion;
  }

  public Money getPromotionalPrice() {
    if (promotion == null) {
      return null;
    }

    BigDecimal multiplier = promotion
      .getDiscount()
      .getValue()
      .subtract(BigDecimal.valueOf(1))
      .abs();

    BigDecimal decimalValue =
        multiplier.multiply(BigDecimal.valueOf(price.getAmountInCents()).movePointLeft(2));

    if (decimalValue.scale() > 2) {
      decimalValue = decimalValue.setScale(2, RoundingMode.HALF_UP);
    }

    int intValue = decimalValue.unscaledValue().intValue();

    return Money.of(intValue);
  }
}
