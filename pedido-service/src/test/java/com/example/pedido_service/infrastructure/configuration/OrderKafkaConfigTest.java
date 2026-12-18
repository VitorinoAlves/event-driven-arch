package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.infrastructure.adapters.in.messaging.dto.CreditResultEventDto;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderKafkaConfigTest {

    @Test
    void shouldBuildCreatedOrderAndCreditResultDltTopics() {
        OrderKafkaConfig config = new OrderKafkaConfig();
        ReflectionTestUtils.setField(config, "orderRequestTopic", "created.order.topic.v1");
        ReflectionTestUtils.setField(config, "creditOrderResultTopic", "credit.order.result.topic.v1");

        NewTopic createdTopic = config.orderRequestTopicBuilder();
        NewTopic dltTopic = config.creditResultDltTopic();

        assertEquals("created.order.topic.v1", createdTopic.name());
        assertEquals("credit.order.result.topic.v1.DLT", dltTopic.name());
    }

    @Test
    void shouldConfigureDedicatedConsumerFactoryWithErrorHandlingDeserializerAndErrorHandler() {
        OrderKafkaConfig config = new OrderKafkaConfig();
        KafkaProperties properties = new KafkaProperties();
        properties.setBootstrapServers(List.of("localhost:9092"));
        properties.getConsumer().setGroupId("order-service-group");

        DefaultErrorHandler errorHandler = config.creditResultErrorHandler(properties);
        try {
            ConcurrentKafkaListenerContainerFactory<String, CreditResultEventDto> factory =
                    config.creditResultKafkaListenerContainerFactory(properties, errorHandler);

            assertNotNull(factory.getConsumerFactory());
            DefaultKafkaConsumerFactory<?, ?> consumerFactory = assertInstanceOf(
                    DefaultKafkaConsumerFactory.class, factory.getConsumerFactory());
            assertInstanceOf(StringDeserializer.class, consumerFactory.getKeyDeserializer());
            assertInstanceOf(ErrorHandlingDeserializer.class, consumerFactory.getValueDeserializer());

            byte[] payload = "{\"orderId\":\"11111111-1111-1111-1111-111111111111\",\"creditApproved\":true}"
                    .getBytes(StandardCharsets.UTF_8);
            Object deserialized = consumerFactory.getValueDeserializer()
                    .deserialize("credit.order.result.topic.v1", payload);

            CreditResultEventDto eventDto = assertInstanceOf(CreditResultEventDto.class, deserialized);
            assertEquals(Boolean.TRUE, eventDto.creditApproved());

            assertSame(errorHandler, ReflectionTestUtils.getField(factory, "commonErrorHandler"));
        } finally {
            config.closeDltProducerFactory();
        }
    }
}
