package com.example.credit_service.application;

import com.example.credit_service.domain.model.CreditResult;
import com.example.credit_service.domain.ports.in.EvaluateOrderCreditCommand;
import com.example.credit_service.domain.ports.in.OrderEventListener;
import com.example.credit_service.domain.ports.out.CreditResultEventPublisher;
import com.example.credit_service.domain.ports.out.CreditResultRepository;

public class OrderEventListenerImpl implements OrderEventListener {

    private final CreditResultRepository creditResultRepository;
    private final CreditResultEventPublisher creditResultEventPublisher;

    public OrderEventListenerImpl(CreditResultRepository creditResultRepository, CreditResultEventPublisher creditResultEventPublisher) {
        this.creditResultRepository = creditResultRepository;
        this.creditResultEventPublisher = creditResultEventPublisher;
    }

    @Override
    public void evaluateOrderCredit(EvaluateOrderCreditCommand command) {
        if(creditResultRepository.findById(command.orderId()).isPresent()) {
            return;
        }

        CreditResult creditResult = new CreditResult(
                command.orderId(),
                command.client(),
                command.totalPrice()
        );

        creditResult.analyzeCredit();

        CreditResult savedResult = creditResultRepository.save(creditResult);
        creditResultEventPublisher.publish(savedResult);
    }
}
