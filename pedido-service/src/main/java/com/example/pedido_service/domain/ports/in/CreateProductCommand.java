package com.example.pedido_service.domain.ports.in;

import java.math.BigDecimal;

public record CreateProductCommand(String name, String description, int amount, BigDecimal price) { }
