package com.ufcirj.shop.domain.money;

import java.math.BigDecimal;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MoneyConverter implements AttributeConverter<Money, BigDecimal> {
  @Override
  public BigDecimal convertToDatabaseColumn(Money balance) {
    return balance.getAmount();
  }

  @Override
  public Money convertToEntityAttribute(BigDecimal amount) {
    return Money.of(amount);
  }
}
