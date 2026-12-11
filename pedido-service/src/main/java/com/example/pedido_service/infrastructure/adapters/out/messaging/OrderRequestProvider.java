package com.example.pedido_service.infrastructure.adapters.out.messaging;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.ports.out.OrderEventPublisher;
import com.example.pedido_service.infrastructure.adapters.out.messaging.dtos.OrderCreatedEvent;
import com.example.pedido_service.infrastructure.adapters.out.messaging.mapper.OrderMessagingMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class OrderRequestProvider implements OrderEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final OrderMessagingMapper orderMessagingMapper;

    public OrderRequestProvider(
            ApplicationEventPublisher applicationEventPublisher,
            OrderMessagingMapper orderMessagingMapper
    ) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.orderMessagingMapper = orderMessagingMapper;
    }

    @Override
    public void sendMessage(Order order) {
        OrderCreatedEvent event = orderMessagingMapper.domainToEvent(order);
        applicationEventPublisher.publishEvent(event);
    }
}
