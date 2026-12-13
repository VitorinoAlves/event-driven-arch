package com.example.credit_service.infrastructure.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class OrderCreditResultKafkaConfig {

    private final String orderCreditResultRequestTopic;

    public OrderCreditResultKafkaConfig(@Value("{$app.kafka.topic.credit-order-result}") String orderRequestTopic) {
        this.orderCreditResultRequestTopic = orderRequestTopic;
    }

    @Bean
    public NewTopic orderCreditResultRequestTopicBuilder() {
        return TopicBuilder
                .name(orderCreditResultRequestTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
