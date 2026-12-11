package com.example.pedido_service.infrastructure.adapters.out.messaging;

import com.example.pedido_service.infrastructure.adapters.out.messaging.dtos.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;


@Component
public class OrderCreatedKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedKafkaListener.class);

    private final String orderRequestTopic;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderCreatedKafkaListener(@Value("${app.kafka.topic.created-order}") String orderRequestTopic,
                                     ObjectMapper objectMapper,
                                     KafkaTemplate<String, String> kafkaTemplate) {
        this.orderRequestTopic = orderRequestTopic;
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        if (event == null || event.id() == null) {
            log.warn("Skipping Kafka publish for invalid OrderCreatedEvent: {}", event);
            return;
        }
        String key = event.id().toString();
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(orderRequestTopic, key, payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish OrderCreatedEvent for orderId={}", key, ex);
                        } else {
                            log.debug("Published OrderCreatedEvent for orderId={} to partition={} offset={}",
                                    key,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.error("Failed to serialize or initiate Kafka send for orderId={}", key, ex);
        }
    }

}
