package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.domain.exceptions.InvalidOrderStateException;
import com.example.pedido_service.domain.exceptions.OrderNotFoundException;
import com.example.pedido_service.infrastructure.adapters.in.messaging.dto.CreditResultEventDto;
import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.KafkaConfigBuilder;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DelegatingByTypeSerializer;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.util.backoff.ExponentialBackOff;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class OrderKafkaConfig {

    @Value("${app.kafka.topic.created-order}")
    private String orderRequestTopic;

    @Value("${app.kafka.topic.credit-order-result}")
    private String creditOrderResultTopic;

    private DefaultKafkaProducerFactory<Object, Object> dltProducerFactory;

    @Bean
    public NewTopic orderRequestTopicBuilder() {
        return TopicBuilder
                .name(orderRequestTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic creditResultDltTopic() {
        return TopicBuilder
                .name(creditOrderResultTopic + ".DLT")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public DefaultErrorHandler creditResultErrorHandler(KafkaProperties kafkaProperties) {
        Map<Class<?>, Serializer<?>> keySerializers = new LinkedHashMap<>();
        keySerializers.put(byte[].class, new ByteArraySerializer());
        keySerializers.put(String.class, new StringSerializer());

        Map<Class<?>, Serializer<?>> valueSerializers = new LinkedHashMap<>();
        valueSerializers.put(byte[].class, new ByteArraySerializer());
        valueSerializers.put(String.class, new StringSerializer());
        valueSerializers.put(Object.class, new JacksonJsonSerializer<>().noTypeInfo());

        DelegatingByTypeSerializer dltKeySerializer = new DelegatingByTypeSerializer(keySerializers, true);
        DelegatingByTypeSerializer dltValueSerializer = new DelegatingByTypeSerializer(valueSerializers, true);

        // Kept private so Spring Boot's default ProducerFactory and KafkaTemplate<String, String> beans stay active.
        this.dltProducerFactory = new DefaultKafkaProducerFactory<>(
                KafkaConfigBuilder.of(kafkaProperties).producer().build(),
                dltKeySerializer,
                dltValueSerializer,
                false
        );

        KafkaTemplate<Object, Object> dltKafkaTemplate = new KafkaTemplate<>(this.dltProducerFactory);
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(dltKafkaTemplate);

        ExponentialBackOff backOff = new ExponentialBackOff(1000L, 2.0);
        backOff.setMaxAttempts(3);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);
        errorHandler.addNotRetryableExceptions(
                OrderNotFoundException.class,
                InvalidOrderStateException.class,
                IllegalArgumentException.class
        );
        return errorHandler;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, CreditResultEventDto> creditResultKafkaListenerContainerFactory(
            KafkaProperties kafkaProperties,
            DefaultErrorHandler creditResultErrorHandler
    ) {
        JacksonJsonDeserializer<CreditResultEventDto> jsonDeserializer =
                new JacksonJsonDeserializer<>(CreditResultEventDto.class, false)
                        .trustedPackages("com.example.pedido_service.infrastructure.adapters.in.messaging.dto");

        ErrorHandlingDeserializer<CreditResultEventDto> valueDeserializer =
                new ErrorHandlingDeserializer<>(jsonDeserializer);

        ConsumerFactory<String, CreditResultEventDto> consumerFactory = new DefaultKafkaConsumerFactory<>(
                KafkaConfigBuilder.of(kafkaProperties).consumer().build(),
                new StringDeserializer(),
                valueDeserializer,
                false
        );

        ConcurrentKafkaListenerContainerFactory<String, CreditResultEventDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(creditResultErrorHandler);
        return factory;
    }

    @PreDestroy
    public void closeDltProducerFactory() {
        if (dltProducerFactory != null) {
            dltProducerFactory.destroy();
        }
    }
}
