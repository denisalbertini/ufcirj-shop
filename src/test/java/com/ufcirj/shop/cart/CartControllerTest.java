package com.ufcirj.shop.cart;

import java.util.LinkedHashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.ufcirj.shop.domain.cart.Cart;
import com.ufcirj.shop.domain.cart.CartController;
import com.ufcirj.shop.domain.cart.CartService;
import com.ufcirj.shop.domain.cart.item.CartItem;
import com.ufcirj.shop.domain.cart.item.CartItemToAdd;
import com.ufcirj.shop.domain.cart.item.CartItemToAlter;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(CartController.class)
public class CartControllerTest {
  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;
  @MockitoBean
  private CartService cartService;

  @Test
  void itShouldGetTheCart() throws Exception {
    LinkedHashSet<CartItem> items = new LinkedHashSet<>();
    Cart cart = Cart.of(items);

    BDDMockito.given(cartService.getCart()).willReturn(cart);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/carts"))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$.size").value(0))
      .andExpect(MockMvcResultMatchers.jsonPath("$.total.amount").value(0));
  }

  @Test
  void itShouldGetTheCartSize() throws Exception {
    int size = 0;

    BDDMockito.given(cartService.getCartSize()).willReturn(size);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/carts/size"))
      .andExpect(MockMvcResultMatchers.status().isOk());
  }

  @Test
  void itShouldAddAnItemToTheCart() throws Exception {
    UUID id = UUID.fromString("189edf2e-49ae-4fab-b778-f6df414df4c1");
    int quantity = 1;
    CartItemToAdd itemToAdd = new CartItemToAdd(id, quantity);

    mockMvc
      .perform(MockMvcRequestBuilders
        .post("/carts/add")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(itemToAdd))
      )
      .andExpect(MockMvcResultMatchers.status().isNoContent());
  }

  @Test
  void itShouldAlterAnItemFromTheCart() throws Exception {
    UUID id = UUID.fromString("189edf2e-49ae-4fab-b778-f6df414df4c1");
    int quantity = 2;
    CartItemToAlter itemToAlter = new CartItemToAlter(id, quantity);

    mockMvc
      .perform(MockMvcRequestBuilders
        .post("/carts/alter")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(itemToAlter))
      )
      .andExpect(MockMvcResultMatchers.status().isNoContent());
  }

  @Test
  void itShouldRemoveAnItemFromTheCart() throws Exception {
    UUID id = UUID.fromString("189edf2e-49ae-4fab-b778-f6df414df4c1");
    LinkedHashSet<CartItem> items = new LinkedHashSet<>();
    Cart cart = Cart.of(items);

    BDDMockito.given(cartService.removeItem(id)).willReturn(cart);

    mockMvc
      .perform(MockMvcRequestBuilders
        .post("/carts/remove")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(id))
      )
      .andExpect(MockMvcResultMatchers.status().isOk());
  }
}
