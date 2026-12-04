package com.example.pedido_service.domain.ports.out;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderStatus;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    boolean updateStatusIfCurrent(UUID orderId, OrderStatus expectedStatus, OrderStatus targetStatus);
}
