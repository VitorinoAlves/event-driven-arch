package com.example.pedido_service.infrastructure.adapters.out.messaging.mapper;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.infrastructure.adapters.out.messaging.dtos.OrderCreatedEvent;
import org.springframework.stereotype.Component;

@Component
public class OrderMessagingMapper {

    public OrderCreatedEvent domainToEvent(Order order) {
        return new OrderCreatedEvent(order.getId(), order.getClient(), order.calculateTotal());
    }
}
