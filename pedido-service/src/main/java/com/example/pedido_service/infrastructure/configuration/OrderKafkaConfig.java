package com.example.pedido_service.infrastructure.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class OrderKafkaConfig {

    @Value("${app.kafka.topic.created-order}")
    private String orderRequestTopic;

    @Bean
    public NewTopic orderRequestTopicBuilder() {
        return TopicBuilder
                .name(orderRequestTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
