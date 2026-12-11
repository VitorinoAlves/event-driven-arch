package com.example.pedido_service.infrastructure.adapters.out.messaging;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderItem;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.infrastructure.adapters.out.messaging.dtos.OrderCreatedEvent;
import com.example.pedido_service.infrastructure.adapters.out.messaging.mapper.OrderMessagingMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRequestProviderTest {

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private OrderMessagingMapper orderMessagingMapper;

    @InjectMocks
    private OrderRequestProvider orderRequestProvider;

    @Test
    void shouldMapOrderAndPublishOrderCreatedEvent() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(UUID.randomUUID(), "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.WAITING_FOR_PAYMENT
        );
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, "Alice", new BigDecimal("100.00"));

        when(orderMessagingMapper.domainToEvent(order)).thenReturn(event);

        orderRequestProvider.sendMessage(order);

        verify(orderMessagingMapper).domainToEvent(order);
        verify(applicationEventPublisher).publishEvent(event);
    }
}
