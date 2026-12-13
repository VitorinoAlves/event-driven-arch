package com.example.credit_service.infrastructure.adapters.in.messaging.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEventDto(
        @JsonProperty("id")
        UUID orderId,
        String client,
        BigDecimal totalPrice
) {
}
