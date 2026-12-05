package com.ufcirj.shop.domain.student;

import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.user.User;
import com.ufcirj.shop.domain.user.UserRole;
import jakarta.persistence.Entity;

@Entity
public class Student extends User {
  protected Student() {
    super();
  }

  private Student(
      String name,
      String surname,
      String registration,
      String email,
      String password,
      Money balance
  ) {
    super(name, surname, registration, email, password, balance);
  }

  public static Student of(
      String name,
      String surname,
      String registration,
      String email,
      String password,
      Money balance
  ) {
    return new Student(name, surname, registration, email, password, balance);
  }

  @Override
  public UserRole getRole() {
    return UserRole.STUDENT;
  }
}
