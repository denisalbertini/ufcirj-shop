package com.ufcirj.shop.domain.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ufcirj.shop.domain.money.Money;

public interface UserRepository extends JpaRepository<User, UUID> {

  Optional<User> findByRegistrationOrEmail(String registration, String email);

  @Query("SELECT u.balance FROM User u WHERE u.id = :id")
  Optional<Money> getBalanceById(@Param("id") UUID id);

  @Modifying
  @Query("UPDATE User u SET u.balance = u.balance - :balance WHERE u.id = :id")
  void subtractBalanceById(@Param("id") UUID id, @Param("balance") int amount);
}
