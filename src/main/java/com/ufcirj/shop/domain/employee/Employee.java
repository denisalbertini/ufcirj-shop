package com.ufcirj.shop.domain.employee;

import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.user.User;
import com.ufcirj.shop.domain.user.UserRole;
import jakarta.persistence.Entity;

@Entity
public class Employee extends User {
  protected Employee() {
    super();
  }

  public Employee(
      String name,
      String surname,
      String registration,
      String email,
      String password,
      Money balance
  ) {
    super(name, surname, registration, email, password, balance);
  }

  @Override
  public UserRole getRole() {
    return UserRole.EMPLOYEE;
  }
}
