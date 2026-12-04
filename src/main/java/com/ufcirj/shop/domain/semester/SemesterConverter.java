package com.ufcirj.shop.domain.semester;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SemesterConverter implements AttributeConverter<Semester, String> {

  @Override
  public String convertToDatabaseColumn(Semester attribute) {
    return attribute.getYear() + "-" + attribute.getHalf();
  }

  @Override
  public Semester convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }

    String[] parts = dbData.split("-");
    int year = Integer.valueOf(parts[0]);
    int half = Integer.valueOf(parts[1]);

    return Semester.of(year, half);
  }
}
