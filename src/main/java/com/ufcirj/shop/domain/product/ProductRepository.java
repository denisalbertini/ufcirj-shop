package com.ufcirj.shop.domain.product;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {
  @Modifying(clearAutomatically = true)
  @Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id")
  void subtractStockById(@Param("id") UUID id, @Param("quantity") int quantity);

  @Modifying(clearAutomatically = true)
  @Query("UPDATE Product p SET p.totalUnitsSold = p.totalUnitsSold + :quantity WHERE p.id = :id")
  void incrementTotalUnitsSold(UUID id, int quantity);
}
