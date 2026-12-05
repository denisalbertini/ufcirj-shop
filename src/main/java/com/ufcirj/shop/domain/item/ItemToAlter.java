package com.ufcirj.shop.domain.item;

import java.util.UUID;
import jakarta.validation.constraints.Min;

public record ItemToAlter(UUID productId, @Min(1) int quantity) {}
