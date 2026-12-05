package com.ufcirj.shop.domain.cart;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.ufcirj.shop.domain.item.Item;
import com.ufcirj.shop.domain.item.ItemConstants;
import com.ufcirj.shop.domain.item.ItemToAdd;
import com.ufcirj.shop.domain.item.ItemToAlter;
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

  public void addItem(ItemToAdd itemToAdd) {
    Product product = productService.getProductById(itemToAdd.productId());

    if (product.getStock() == 0) {
      throw new HttpException(HttpStatus.BAD_REQUEST, CartMessages.INVALID_PRODUCT);
    }

    Item item = Item.of(itemToAdd.quantity(), product);

    Cart cart = cartRepository.get();

    cart.add(item);

    cartRepository.save(cart);
  }

  public void alterItem(ItemToAlter itemToAlter) {
    Cart cart = cartRepository.get();

    cart.alter(itemToAlter.productId(), itemToAlter.quantity());

    cartRepository.save(cart);
  }

  public Cart removeItem(UUID productId) {
    Product product = productService.getProductById(productId);

    Item item = Item.of(ItemConstants.PLACEHOLDER_QUANTITY, product);

    Cart cart = cartRepository.get();

    cart.remove(item);

    cartRepository.save(cart);

    return cart;
  }
}
