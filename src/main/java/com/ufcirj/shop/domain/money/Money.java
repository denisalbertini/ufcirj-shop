package com.ufcirj.shop.domain.money;

import com.ufcirj.shop.exception.HttpException;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.http.HttpStatus;

@Embeddable
public class Money {
  private BigDecimal amount;

  protected Money() {
  }

  private Money(BigDecimal amount) {
    this.amount = amount;
  }

  public static Money of(BigDecimal amount) {
    if (amount.compareTo(BigDecimal.ZERO) == -1) {
      throw new HttpException(HttpStatus.BAD_REQUEST, MoneyMessages.INVALID_AMOUNT);
    }

    if (amount.scale() != 2) {
      amount = amount.setScale(2, RoundingMode.FLOOR);
    }

    return new Money(amount);
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getFormattedAmount() {
    return NumberFormat.getNumberInstance(Locale.of("pt", "BR")).format(amount);
  }

  public void add(Money value) {
    amount = amount.add(value.getAmount());
  }

  public void deduct(Money value) {
    BigDecimal deductor = value.getAmount();

    if (amount.compareTo(deductor) == -1) {
      return;
    }

    amount = amount.subtract(deductor);
  }

  public void multiply(BigDecimal value) {
    BigDecimal multipliedAmount = amount.multiply(value);

    if (value.compareTo(BigDecimal.ZERO) >= 0 && value.compareTo(BigDecimal.ONE) <= 0) {
      multipliedAmount = multipliedAmount.setScale(2, RoundingMode.CEILING);
    } else if (value.compareTo(BigDecimal.ONE) == 1) {
      multipliedAmount = multipliedAmount.setScale(2, RoundingMode.FLOOR);
    }

    amount = multipliedAmount;
  }
}
