package com.ufcirj.shop.domain.money;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import org.springframework.http.HttpStatus;

import com.ufcirj.shop.exception.HttpException;

public class Money {

  private int amountInCents;

  protected Money() {
  }

  public Money(int amountInCents) {
    this.validateAmountInCents(amountInCents);

    this.amountInCents = amountInCents;
  }

  public int getAmountInCents() {
    return amountInCents;
  }

  public String getFormattedAmount() {
    return NumberFormat.getNumberInstance(Locale.of("pt", "BR"))
        .format(BigDecimal.valueOf(this.amountInCents).movePointLeft(2));
  }

  private void validateAmountInCents(int amountInCents) {
    if (amountInCents < 0) {
      throw new HttpException(HttpStatus.BAD_REQUEST, MoneyMessages.INVALID_AMOUNT);
    }
  }

  public void add(Money amount) {
    this.amountInCents += amount.getAmountInCents();
  }

  public void deduct(Money amount) {
    this.amountInCents -= amount.getAmountInCents();
  }
}
