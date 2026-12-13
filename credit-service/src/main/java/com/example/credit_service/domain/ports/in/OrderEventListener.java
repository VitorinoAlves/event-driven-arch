package com.example.credit_service.domain.ports.in;

public interface OrderEventListener {
    void evaluateOrderCredit(EvaluateOrderCreditCommand command);
}
