package com.ufcirj.shop.domain.promotion;

import com.ufcirj.shop.domain.percentage.Percentage;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.UUID;

@Entity
public class Promotion {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private String description;
  private Percentage discount;

  protected Promotion() {
  }

  public Promotion(String description, Percentage discount) {
    this.description = description;
    this.discount = discount;
  }

  public UUID getId() {
    return id;
  }

  public String getDescription() {
    return description;
  }

  public Percentage getDiscount() {
    return discount;
  }
}
