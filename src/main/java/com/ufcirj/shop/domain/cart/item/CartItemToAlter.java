package com.ufcirj.shop.domain.cart.item;

import java.util.UUID;
import jakarta.validation.constraints.Min;

public record CartItemToAlter(UUID productId, @Min(1) int quantity) {}
