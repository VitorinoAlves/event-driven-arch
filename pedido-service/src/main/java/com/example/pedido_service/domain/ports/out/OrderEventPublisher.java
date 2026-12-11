package com.example.pedido_service.domain.ports.out;

import com.example.pedido_service.domain.model.Order;

public interface OrderEventPublisher {
    void sendMessage(Order order);
}
