package com.ufcirj.shop.product;

import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.product.Product;
import com.ufcirj.shop.domain.product.ProductController;
import com.ufcirj.shop.domain.product.ProductService;
import com.ufcirj.shop.domain.semester.Semester;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {
  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private ProductService productService;

  @Test
  void itShouldGetTheProductsPage() throws Exception {
    List<Product> products = List.of(
        new Product("name", "imageUrl", 0, Semester.of(2026, 2), Money.of(0)),
        new Product("name", "imageUrl", 0, Semester.of(2026, 2), Money.of(0))
    );
    Pageable pageable = PageRequest.of(0, 1);
    int totalCount = 4;
    Page<Product> productsPage = new PageImpl<>(products, pageable, totalCount);

    BDDMockito.given(productService.getProductsPage(0, 1)).willReturn(productsPage);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/products?page=0&size=1"))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$.number").value(productsPage.getNumber()))
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.totalPages")
        .value(productsPage.getTotalPages()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.first").value(productsPage.isFirst()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.last").value(productsPage.isLast()));
  }

  @Test
  void itShouldGetProductById() throws Exception {
    Product product = new Product("name", "imageUrl", 0, Semester.of(2026, 2), Money.of(0));
    UUID id = UUID.fromString("84490d7b-5f06-4443-b064-ef1cd76b9ced");

    BDDMockito.given(productService.getProductById(id)).willReturn(product);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/products/" + id))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(product.getName()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.imageUrl").value(product.getImageUrl()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.stock").value(product.getStock()))
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.release.year")
        .value(product.getRelease().getYear())
      )
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.release.half")
        .value(product.getRelease().getHalf())
      )
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.price.amountInCents")
        .value(product.getPrice().getAmountInCents())
      )
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.price.formattedAmount")
        .value(product.getPrice().getFormattedAmount())
      )
      .andExpect(MockMvcResultMatchers.jsonPath("$.promotion").value(product.getPromotion()))
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.totalUnitsSold")
        .value(product.getTotalUnitsSold())
      );
  }
}
