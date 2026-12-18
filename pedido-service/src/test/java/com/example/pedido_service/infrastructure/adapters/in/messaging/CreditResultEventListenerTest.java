package com.example.pedido_service.infrastructure.adapters.in.messaging;

import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.infrastructure.adapters.in.messaging.dto.CreditResultEventDto;
import com.example.pedido_service.infrastructure.adapters.in.messaging.mapper.CreditResultMessagingMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.annotation.KafkaListener;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CreditResultEventListenerTest {

    @Mock
    private OrderService orderService;

    private CreditResultEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new CreditResultEventListener(orderService, new CreditResultMessagingMapper());
    }

    @Test
    void shouldMapAndDelegateCreditResultEvent() {
        UUID orderId = UUID.randomUUID();
        CreditResultEventDto eventDto = new CreditResultEventDto(orderId, "Alice", new BigDecimal("120.00"), true);

        listener.consume(eventDto, 0, 5L);

        verify(orderService).analyzeCreditResult(new CreditResultCommand(orderId, true));
    }

    @Test
    void shouldRejectInvalidEventWithoutCallingOrderService() {
        CreditResultEventDto missingDecision = new CreditResultEventDto(
                UUID.randomUUID(), "Alice", new BigDecimal("120.00"), null
        );

        assertThrows(IllegalArgumentException.class, () -> listener.consume(missingDecision, 0, 5L));
        assertThrows(IllegalArgumentException.class, () -> listener.consume(null, 0, 5L));

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldBindKafkaListenerToDedicatedContainerFactory() throws NoSuchMethodException {
        Method method = CreditResultEventListener.class.getMethod(
                "consume", CreditResultEventDto.class, Integer.class, Long.class
        );
        KafkaListener annotation = method.getAnnotation(KafkaListener.class);

        assertNotNull(annotation);
        assertEquals("${app.kafka.topic.credit-order-result}", annotation.topics()[0]);
        assertEquals("creditResultKafkaListenerContainerFactory", annotation.containerFactory());
    }
}
