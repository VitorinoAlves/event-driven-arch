package com.example.credit_service.infrastructure.adapters.out.messaging.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditResultEventDto(
        UUID orderId,
        String client,
        BigDecimal totalPrice,
        boolean creditApproved
) {
}
