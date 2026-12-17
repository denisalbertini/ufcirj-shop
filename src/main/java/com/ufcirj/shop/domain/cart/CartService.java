package com.ufcirj.shop.domain.cart;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.cart.item.CartItemConstants;
import com.ufcirj.shop.domain.cart.item.CartItemToAdd;
import com.ufcirj.shop.domain.cart.item.CartItemToAlter;
import com.ufcirj.shop.domain.product.Product;
import com.ufcirj.shop.domain.product.ProductService;
import com.ufcirj.shop.exception.HttpException;

@Service
public class CartService {
  private final CartRepository cartRepository;
  private final ProductService productService;

  public CartService(CartRepository cartRepository, ProductService productService) {
    this.cartRepository = cartRepository;
    this.productService = productService;
  }

  public Cart getCart() {
    return cartRepository.get();
  }

  public int getCartSize() {
    return cartRepository.get().getSize();
  }

  public void addItem(CartItemToAdd itemToAdd) {
    Product product = productService.getProductById(itemToAdd.productId());

    if (product.getStock() == 0) {
      throw new HttpException(HttpStatus.BAD_REQUEST, CartMessages.INVALID_PRODUCT);
    }

    CartItem item = CartItem.of(itemToAdd.quantity(), product);

    Cart cart = cartRepository.get();

    cart.add(item);

    cartRepository.save(cart);
  }

  public void alterItem(CartItemToAlter itemToAlter) {
    UUID id = itemToAlter.productId();
    int quantity = itemToAlter.quantity();

    Product product = productService.getProductById(id);
    int stock = product.getStock();

    if (stock == 0) {
      removeItem(id);

      throw new HttpException(HttpStatus.BAD_REQUEST);
    }

    if (stock < quantity) {
      quantity = stock;
    }

    Cart cart = cartRepository.get();

    cart.alter(itemToAlter.productId(), itemToAlter.quantity());

    cartRepository.save(cart);
  }

  public Cart removeItem(UUID productId) {
    Product product = productService.getProductById(productId);

    CartItem item = CartItem.of(CartItemConstants.PLACEHOLDER_QUANTITY, product);

    Cart cart = cartRepository.get();

    cart.remove(item);

    cartRepository.save(cart);

    return cart;
  }
}
