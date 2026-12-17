package com.ufcirj.shop.domain.user;

import com.ufcirj.shop.domain.money.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "\"user\"")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role")
public abstract class User {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private String name;
  private String surname;
  private String registration;
  private String email;
  private String password;
  @Embedded
  @AttributeOverride(name = "amount", column = @Column(name = "balance"))
  private Money balance;

  protected User() {
  }

  protected User(
      String name,
      String surname,
      String registration,
      String email,
      String password,
      Money balance
  ) {
    this.name = name;
    this.surname = surname;
    this.registration = registration;
    this.email = email;
    this.password = password;
    this.balance = balance;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getSurname() {
    return surname;
  }

  public String getRegistration() {
    return registration;
  }

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }

  public Money getBalance() {
    return balance;
  }

  public abstract UserRole getRole();

  public String getFullName() {
    return name + " " + surname;
  }
}
