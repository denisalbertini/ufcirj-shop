package com.ufcirj.shop.domain.product;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.ufcirj.shop.exception.HttpException;

@Service
public class ProductService {

  private final ProductRepository productRepository;

  public ProductService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  public Page<Product> getProductsPage(int pageNumber, int pageSize) {
    Pageable pageable = PageRequest.of(pageNumber, pageSize);

    return this.productRepository.findAll(pageable);
  }

  public Product getProductById(UUID id) {
    Optional<Product> record = this.productRepository.findById(id);

    if (record.isEmpty()) {
      throw new HttpException(HttpStatus.NOT_FOUND, ProductMessages.NOT_FOUND);
    }

    return record.get();
  }
}
