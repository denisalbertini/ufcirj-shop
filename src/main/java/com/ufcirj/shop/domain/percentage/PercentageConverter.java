package com.ufcirj.shop.domain.percentage;

import java.math.BigDecimal;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PercentageConverter implements AttributeConverter<Percentage, BigDecimal> {

  @Override
  public BigDecimal convertToDatabaseColumn(Percentage attribute) {
    return attribute.getValue();
  }

  @Override
  public Percentage convertToEntityAttribute(BigDecimal dbData) {
    return Percentage.of(dbData);
  }
}
