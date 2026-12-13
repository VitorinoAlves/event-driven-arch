package com.example.credit_service.infrastructure.adapters.out.messaging.dto;

import com.example.credit_service.domain.model.CreditResult;
import com.example.credit_service.domain.ports.out.CreditResultEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CreditResultKafkaPublisher implements CreditResultEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicName;

    public CreditResultKafkaPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topic.credit-order-result}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    @Override
    public void publish(CreditResult creditResult) {
        CreditResultEventDto eventDto = toDto(creditResult);
        String key = creditResult.getOrderId().toString();

        kafkaTemplate.send(topicName, key, eventDto)
                .whenComplete((result, ex) -> {
                    if(ex != null) {
                        log.error("Failed to publish credit result for orderId={} to topic={}",
                                key, topicName, ex);
                    } else {
                        log.info("Published credit result (approved={}) for orderId={} to topic={} partition={} offset={}",
                                eventDto.creditApproved(),
                                key,
                                topicName,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }

    private CreditResultEventDto toDto(CreditResult creditResult) {
        return new CreditResultEventDto(
                creditResult.getOrderId(),
                creditResult.getClient(),
                creditResult.getTotalPrice(),
                creditResult.isCreditApproved()
        );
    }
}
