package com.ufcirj.shop.domain.cart;

import java.util.LinkedHashSet;
import org.springframework.stereotype.Component;
import com.ufcirj.shop.session.Session;

@Component
public class CartRepository {
  private final Session session;

  public CartRepository(Session session) {
    this.session = session;
  }

  public void save(Cart cart) {
    session.setAttribute(CartConstants.SESSION_KEY, cart);
  }

  public Cart get() {
    Object record = session.getAttribute(CartConstants.SESSION_KEY);
    Cart cart;

    if (record instanceof Cart existingCart) {
      cart = existingCart;
    } else {
      cart = Cart.of(new LinkedHashSet<>());
      save(cart);
    }

    return cart;
  }
}
