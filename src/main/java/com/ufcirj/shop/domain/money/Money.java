package com.ufcirj.shop.domain.money;

import com.ufcirj.shop.exception.HttpException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.http.HttpStatus;

public class Money {
  private int amountInCents;

  protected Money() {
  }

  private Money(int amountInCents) {
    this.amountInCents = amountInCents;
  }

  public static Money of(int amountInCents) {
    if (amountInCents < 0) {
      throw new HttpException(HttpStatus.BAD_REQUEST, MoneyMessages.INVALID_AMOUNT);
    }

    return new Money(amountInCents);
  }

  public int getAmountInCents() {
    return amountInCents;
  }

  public String getFormattedAmount() {
    return NumberFormat
      .getNumberInstance(Locale.of("pt", "BR"))
      .format(BigDecimal.valueOf(this.amountInCents).movePointLeft(2));
  }

  public void add(Money amount) {
    this.amountInCents += amount.getAmountInCents();
  }

  public void deduct(Money amount) {
    this.amountInCents -= amount.getAmountInCents();
  }
}
