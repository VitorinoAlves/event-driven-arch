package com.example.credit_service.infrastructure.configuration;

import com.example.credit_service.application.OrderEventListenerImpl;
import com.example.credit_service.domain.ports.in.OrderEventListener;
import com.example.credit_service.domain.ports.out.CreditResultEventPublisher;
import com.example.credit_service.domain.ports.out.CreditResultRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public OrderEventListener orderEventListener(
            CreditResultRepository creditResultRepository,
            CreditResultEventPublisher creditResultEventPublisher
    ) {
        return new OrderEventListenerImpl(creditResultRepository, creditResultEventPublisher);
    }
}
