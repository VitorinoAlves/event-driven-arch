package com.example.pedido_service.infrastructure.adapters.in.messaging.dto;


import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditResultEventDto(
        @NotNull
        UUID orderId,
        String client,
        BigDecimal totalPrice,
        @NotNull
        Boolean creditApproved
) {
}
