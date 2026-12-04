package com.ufcirj.shop.domain.percentage;

import com.ufcirj.shop.exception.HttpException;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;

public class Percentage {
  private BigDecimal value;

  protected Percentage() {
  }

  private Percentage(BigDecimal value) {
    this.value = value;
  }

  public static Percentage of(BigDecimal value) {
    if (value.compareTo(BigDecimal.valueOf(0)) < 0
        || value.compareTo(BigDecimal.valueOf(100)) > 0) {
      throw new HttpException(HttpStatus.BAD_REQUEST, PercentageMessages.INVALID_VALUE);
    }

    return new Percentage(value);
  }

  public BigDecimal getValue() {
    return value;
  }
}
