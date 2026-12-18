package com.example.pedido_service.domain.ports.in;

import com.example.pedido_service.domain.model.Order;

import java.util.UUID;

public interface OrderService {
    Order createOrder(CreateOrderCommand command);
    Order getOrder(UUID id);
    void cancelOrder(UUID id);
    void analyzeCreditResult(CreditResultCommand command);
}
