package com.example.pedido_service.infrastructure.adapters.in.dtos;

import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotBlank(message = "Order client cannot be null or blank")
        String client,
        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        List<CreateOrderRequest.OrderItemRequest> items) {

    public record OrderItemRequest(
            @NotNull(message = "Product ID cannot be null or blank")
            UUID productId,
            @NotNull(message = "Product quantity is required")
            @Positive(message = "Product quantity must be greater than 0")
            int quantity
    ) { }
}
