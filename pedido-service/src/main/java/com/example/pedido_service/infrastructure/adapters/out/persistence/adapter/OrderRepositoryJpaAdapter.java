package com.example.pedido_service.infrastructure.adapters.out.persistence.adapter;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.ports.out.OrderRepository;

import java.util.Optional;
import java.util.UUID;

public class OrderRepositoryJpaAdapter implements OrderRepository {

    private final OrderRepository orderRepository;

    public OrderRepositoryJpaAdapter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }


    @Override
    public Order save(Order order) {
        return null;
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.empty();
    }
}
