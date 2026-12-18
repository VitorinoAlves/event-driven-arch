package com.example.pedido_service.infrastructure.adapters.in.messaging.mapper;

import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.infrastructure.adapters.in.messaging.dto.CreditResultEventDto;
import org.springframework.stereotype.Component;

@Component
public class CreditResultMessagingMapper {

    public CreditResultCommand eventToCommand(CreditResultEventDto eventDto) {
        if (eventDto == null) {
            throw new IllegalArgumentException("CreditResultEventDto must not be null");
        }
        if (eventDto.orderId() == null) {
            throw new IllegalArgumentException("CreditResultEventDto.orderId must not be null");
        }
        if (eventDto.creditApproved() == null) {
            throw new IllegalArgumentException("CreditResultEventDto.creditApproved must not be null");
        }

        return new CreditResultCommand(
                eventDto.orderId(),
                eventDto.creditApproved()
        );
    }
}
