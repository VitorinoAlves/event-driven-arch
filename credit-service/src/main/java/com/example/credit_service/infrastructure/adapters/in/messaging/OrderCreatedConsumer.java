package com.example.credit_service.infrastructure.adapters.in.messaging;

import com.example.credit_service.domain.ports.in.EvaluateOrderCreditCommand;
import com.example.credit_service.domain.ports.in.OrderEventListener;
import com.example.credit_service.infrastructure.adapters.in.messaging.dto.OrderCreatedEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedConsumer {

    private final OrderEventListener orderEventListener;

    @KafkaListener(topics = "${app.kafka.topic.created-order}")
    public void consume(OrderCreatedEventDto event) {
        log.info("Received order created event for orderId={}", event.orderId());

        EvaluateOrderCreditCommand command = new EvaluateOrderCreditCommand(
                event.orderId(),
                event.client(),
                event.totalPrice()
        );

        orderEventListener.evaluateOrderCredit(command);
    }
}
