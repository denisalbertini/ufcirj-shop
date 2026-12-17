package com.ufcirj.shop.order;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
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
import com.ufcirj.shop.domain.cart.Cart;
import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.order.Order;
import com.ufcirj.shop.domain.order.OrderController;
import com.ufcirj.shop.domain.order.OrderService;
import com.ufcirj.shop.domain.student.Student;
import com.ufcirj.shop.domain.user.User;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {
  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private OrderService orderService;

  @Test
  void itShouldRegisterAnOrder() throws Exception {
    UUID id = UUID.randomUUID();

    BDDMockito.given(orderService.registerOrder()).willReturn(id);

    mockMvc
      .perform(MockMvcRequestBuilders.post("/orders/place"))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$").value(id.toString()));
  }

  @Test
  void itShouldGetAnOrderById() throws Exception {
    UUID id = UUID.randomUUID();
    User user =
        Student.of(
            "name",
            "surname",
            "registration",
            "email",
            "password",
            Money.of(BigDecimal.ZERO)
    );
    Cart cart = Cart.of(new LinkedHashSet<>());
    Order order = Order.of(user, cart);

    BDDMockito.given(orderService.getOrderById(id)).willReturn(order);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/orders/" + id))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$.orderNumber").isNumber())
      .andExpect(MockMvcResultMatchers.jsonPath("$.date").isString())
      .andExpect(MockMvcResultMatchers.jsonPath("$.user").exists())
      .andExpect(MockMvcResultMatchers.jsonPath("$.items").isEmpty())
      .andExpect(MockMvcResultMatchers.jsonPath("$.total.amount").exists());
  }

  @Test
  void itShouldGetAnOrderPage() throws Exception {
    User user =
        Student.of(
            "name",
            "surname",
            "registration",
            "email",
            "password",
            Money.of(BigDecimal.ZERO)
    );
    Cart cart = Cart.of(new LinkedHashSet<>());
    Order order = Order.of(user, cart);
    List<Order> orders = List.of(order, order);
    int pageNumber = 0;
    int pageSize = 1;
    Pageable pageable = PageRequest.of(pageNumber, pageSize);
    int totalCount = 4;
    Page<Order> page = new PageImpl<>(orders, pageable, totalCount);

    BDDMockito.given(orderService.getOrderPageForUser(pageNumber, pageSize)).willReturn(page);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/orders?page=" + pageNumber + "&size=" + pageSize))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$.number").value(page.getNumber()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.totalPages").value(page.getTotalPages()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.first").value(page.isFirst()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.last").value(page.isLast()));
  }
}
