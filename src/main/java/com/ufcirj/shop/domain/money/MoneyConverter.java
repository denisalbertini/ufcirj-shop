package com.ufcirj.shop.domain.money;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MoneyConverter implements AttributeConverter<Money, Integer> {

  @Override
  public Integer convertToDatabaseColumn(Money balance) {
    return balance.getAmountInCents();
  }

  @Override
  public Money convertToEntityAttribute(Integer amountInCents) {
    return new Money(amountInCents);
  }
}
