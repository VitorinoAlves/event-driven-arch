package com.example.pedido_service.infrastructure.adapters.in.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(UUID id, String name, String description, int amount, BigDecimal price) {
}
