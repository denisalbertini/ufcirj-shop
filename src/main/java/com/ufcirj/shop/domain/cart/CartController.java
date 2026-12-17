package com.ufcirj.shop.domain.cart;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.ufcirj.shop.domain.cart.item.CartItemToAdd;
import com.ufcirj.shop.domain.cart.item.CartItemToAlter;
import jakarta.validation.Valid;

@RestController
@RequestMapping("carts")
public class CartController {
  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  @GetMapping
  public Cart getCart() {
    return cartService.getCart();
  }

  @GetMapping("size")
  public int getCartSize() {
    return cartService.getCartSize();
  }

  @PostMapping("add")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void addItem(@RequestBody @Valid CartItemToAdd itemToAdd) {
    cartService.addItem(itemToAdd);
  }

  @PostMapping("alter")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void alterItem(@RequestBody @Valid CartItemToAlter itemToAlter) {
    cartService.alterItem(itemToAlter);
  }

  @PostMapping("remove")
  public Cart removeItem(@RequestBody UUID productId) {
    return cartService.removeItem(productId);
  }
}
