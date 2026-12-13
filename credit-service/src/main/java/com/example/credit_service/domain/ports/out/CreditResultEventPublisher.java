package com.example.credit_service.domain.ports.out;

import com.example.credit_service.domain.model.CreditResult;

public interface CreditResultEventPublisher {
    void publish(CreditResult creditResult);
}
