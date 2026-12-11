package com.example.pedido_service.infrastructure.adapters.out.messaging.mapper;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderItem;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.infrastructure.adapters.out.messaging.dtos.OrderCreatedEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderMessagingMapperTest {

    private final OrderMessagingMapper mapper = new OrderMessagingMapper();

    @Test
    void shouldMapOrderToOrderCreatedEventWithCalculatedTotal() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(
                orderId,
                "Alice",
                List.of(
                        new OrderItem(UUID.randomUUID(), "Mouse", 2, new BigDecimal("50.00")),
                        new OrderItem(UUID.randomUUID(), "Keyboard", 1, new BigDecimal("150.00"))
                ),
                OrderStatus.WAITING_FOR_PAYMENT
        );

        OrderCreatedEvent event = mapper.domainToEvent(order);

        assertEquals(orderId, event.id());
        assertEquals("Alice", event.client());
        assertEquals(new BigDecimal("250.00"), event.totalPrice());
    }
}
