package com.example.pedido_service.domain.ports.in;

import com.example.pedido_service.domain.model.OrderStatus;

import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(String client, List<OrderItemCommand> items) {
    public record OrderItemCommand(
            UUID productId,
            int quantity
    ) {

    }
}
