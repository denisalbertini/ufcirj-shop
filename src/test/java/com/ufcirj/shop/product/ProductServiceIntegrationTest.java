package com.ufcirj.shop.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.product.Product;
import com.ufcirj.shop.domain.product.ProductMessages;
import com.ufcirj.shop.domain.product.ProductService;
import com.ufcirj.shop.domain.promotion.Promotion;
import com.ufcirj.shop.domain.semester.Semester;
import com.ufcirj.shop.exception.HttpException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
@Sql(scripts = "/sql/product_test_data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
public class ProductServiceIntegrationTest {
  @Container
  @ServiceConnection
  private static final PostgreSQLContainer postgres =
      new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));
  @Autowired
  private ProductService productService;

  @Test
  void itShouldReturnTheFirstProductsPage() {
    Page<Product> productsPage = productService.getProductsPage(0, 2);

    assertEquals(0, productsPage.getNumber());
    assertEquals(2, productsPage.getTotalPages());
    assertEquals(true, productsPage.hasNext());
    assertEquals(false, productsPage.hasPrevious());
  }

  @Test
  void itShouldReturnTheSecondProductsPage() {
    Page<Product> productsPage = productService.getProductsPage(1, 2);

    assertEquals(1, productsPage.getNumber());
    assertEquals(2, productsPage.getTotalPages());
    assertEquals(false, productsPage.hasNext());
    assertEquals(true, productsPage.hasPrevious());
  }

  @Test
  void itShouldThrowWhenTryingToGetProductThatDoesNotExist() {
    HttpException e = assertThrows(HttpException.class, () -> productService.getProductById(UUID.fromString(
        "75590d7b-5f06-4443-b064-ef1cd76b9ced"
    )));

    assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    assertEquals(List.of(ProductMessages.NOT_FOUND), e.getErrors());
  }

  @Test
  void itShouldGetAProductWithNoPromotionById() {
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");
    String name = "Neko Shirt";
    String imageUrl = "/src/img/neko_shirt.webp";
    int stock = 120;
    int totalUnitsSold = 450;
    Semester release = Semester.of(2024, 1);
    Money price = Money.of(BigDecimal.valueOf(59.90));
    Promotion promotion = null;

    Product product = productService.getProductById(id);

    assertEquals(id, product.getId());
    assertEquals(name, product.getName());
    assertEquals(imageUrl, product.getImageUrl());
    assertEquals(stock, product.getStock());
    assertEquals(totalUnitsSold, product.getTotalUnitsSold());
    assertEquals(release.getHalf(), product.getRelease().getHalf());
    assertEquals(release.getYear(), product.getRelease().getYear());
    assertEquals(price.getAmount(), product.getPrice().getAmount());
    assertEquals(promotion, product.getPromotion());
  }

  @Test
  void itShouldGetAProductWithPromotionById() {
    UUID id = UUID.fromString("ecfe344b-1437-4774-a4b5-580a2dc4ae7d");
    String name = "Black Jeans";
    String imageUrl = "/src/img/black_jeans.webp";
    int stock = 0;
    int totalUnitsSold = 320;
    Semester release = Semester.of(2024, 2);
    Money price = Money.of(BigDecimal.valueOf(129.90));
    String promotionDescription = "Black Friday";
    BigDecimal promotionalPriceAmount = BigDecimal.valueOf(97.43);

    Product product = productService.getProductById(id);

    assertEquals(id, product.getId());
    assertEquals(name, product.getName());
    assertEquals(imageUrl, product.getImageUrl());
    assertEquals(stock, product.getStock());
    assertEquals(totalUnitsSold, product.getTotalUnitsSold());
    assertEquals(release.getHalf(), product.getRelease().getHalf());
    assertEquals(release.getYear(), product.getRelease().getYear());
    assertEquals(price.getAmount(), product.getPrice().getAmount());
    assertEquals(promotionDescription, product.getPromotion().getDescription());
    assertEquals(promotionalPriceAmount, product.getPromotionalPrice().getAmount());
  }
}
