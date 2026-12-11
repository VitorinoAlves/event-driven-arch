package com.example.pedido_service.infrastructure.adapters.out.messaging.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEvent(UUID id, String client, BigDecimal totalPrice) {
}
