package com.ufcirj.shop.domain.order;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("orders")
public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping("place")
  public UUID registerOrder() {
    return orderService.registerOrder();
  }

  @GetMapping("{id}")
  public Order getOrderById(@PathVariable UUID id) {
    return orderService.getOrderById(id);
  }

  @GetMapping
  public Page<Order> getOrderPageForUser(
      @RequestParam("page") int pageNumber,
      @RequestParam("size") int pageSize
  ) {
    return orderService.getOrderPageForUser(pageNumber, pageSize);
  }
}
