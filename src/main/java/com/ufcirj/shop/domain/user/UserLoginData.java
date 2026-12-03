package com.ufcirj.shop.domain.user;

import jakarta.validation.constraints.NotBlank;

public record UserLoginData(
                @NotBlank String identifier,
                @NotBlank String password) {
}
