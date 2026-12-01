package com.example.pedido_service.infrastructure.adapters.in.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank(message = "Product name cannot be null or blank")
        String name,
        String description,
        @PositiveOrZero(message = "Stock amount must be greater than or equal to 0")
        int amount,
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0")
        BigDecimal price
) {
}
