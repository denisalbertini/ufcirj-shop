package com.ufcirj.shop.domain.product;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("products")
public class ProductController {
  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping
  public Page<Product> getProductsPage(
      @RequestParam("page") int pageNumber,
      @RequestParam("size") int pageSize
  ) {
    return this.productService.getProductsPage(pageNumber, pageSize);
  }

  @GetMapping("{id}")
  public Product getProductById(@PathVariable UUID id) {
    return this.productService.getProductById(id);
  }
}
