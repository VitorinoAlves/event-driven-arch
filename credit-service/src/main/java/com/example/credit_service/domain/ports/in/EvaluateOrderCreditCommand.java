package com.example.credit_service.domain.ports.in;

import java.math.BigDecimal;
import java.util.UUID;

public record EvaluateOrderCreditCommand(
        UUID orderId,
        String client,
        BigDecimal totalPrice
) {
}
