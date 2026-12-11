package com.example.pedido_service.infrastructure.adapters.out.messaging;

import com.example.pedido_service.infrastructure.adapters.out.messaging.dtos.OrderCreatedEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderCreatedKafkaListenerTest {

    private static final String TOPIC = "created.order.topic.v1";

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    private OrderCreatedKafkaListener listener;

    @BeforeEach
    void setUp() {
        listener = new OrderCreatedKafkaListener(TOPIC, objectMapper, kafkaTemplate);
    }

    @Test
    void shouldSerializeAndSendEventToKafkaWithOrderIdAsKey() {
        UUID orderId = UUID.randomUUID();
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, "Alice", new BigDecimal("100.00"));
        String json = "{\"id\":\"" + orderId + "\",\"client\":\"Alice\",\"totalPrice\":100.00}";

        @SuppressWarnings("unchecked")
        SendResult<String, String> sendResult = mock(SendResult.class);
        RecordMetadata metadata = new RecordMetadata(new TopicPartition(TOPIC, 0), 0L, 0, 0L, 0, 0);
        when(sendResult.getRecordMetadata()).thenReturn(metadata);
        when(objectMapper.writeValueAsString(event)).thenReturn(json);
        when(kafkaTemplate.send(TOPIC, orderId.toString(), json))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        assertDoesNotThrow(() -> listener.onOrderCreated(event));

        verify(objectMapper).writeValueAsString(event);
        verify(kafkaTemplate).send(TOPIC, orderId.toString(), json);
    }

    @Test
    void shouldNotThrowWhenKafkaFutureCompletesExceptionally() {
        UUID orderId = UUID.randomUUID();
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, "Alice", new BigDecimal("100.00"));
        String json = "{}";

        when(objectMapper.writeValueAsString(event)).thenReturn(json);
        CompletableFuture<SendResult<String, String>> failedFuture = new CompletableFuture<>();
        failedFuture.completeExceptionally(new RuntimeException("Broker unavailable"));
        when(kafkaTemplate.send(TOPIC, orderId.toString(), json)).thenReturn(failedFuture);

        assertDoesNotThrow(() -> listener.onOrderCreated(event));

        verify(kafkaTemplate).send(TOPIC, orderId.toString(), json);
    }

    @Test
    void shouldNotThrowWhenSerializationFails() {
        UUID orderId = UUID.randomUUID();
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, "Alice", new BigDecimal("100.00"));

        when(objectMapper.writeValueAsString(event)).thenThrow(new RuntimeException("Serialization error"));

        assertDoesNotThrow(() -> listener.onOrderCreated(event));

        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    void shouldSkipWhenEventOrOrderIdIsNull() {
        listener.onOrderCreated(null);
        listener.onOrderCreated(new OrderCreatedEvent(null, "Alice", new BigDecimal("100.00")));

        verifyNoInteractions(objectMapper, kafkaTemplate);
    }

    @Test
    void shouldDeclareAfterCommitTransactionalEventListener() throws NoSuchMethodException {
        Method method = OrderCreatedKafkaListener.class.getMethod("onOrderCreated", OrderCreatedEvent.class);
        TransactionalEventListener annotation = method.getAnnotation(TransactionalEventListener.class);

        assertNotNull(annotation);
        assertEquals(TransactionPhase.AFTER_COMMIT, annotation.phase());
    }
}
