package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class TransactionalOrderService implements OrderService {

    private final OrderService delegate;

    public TransactionalOrderService(OrderService delegate) {
        this.delegate = delegate;
    }

    @Override
    @Transactional
    public Order createOrder(CreateOrderCommand command) {
        return delegate.createOrder(command);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(UUID id) {
        return delegate.getOrder(id);
    }

    @Override
    @Transactional
    public void cancelOrder(UUID id) {
        delegate.cancelOrder(id);
    }

    @Override
    @Transactional
    public void analyzeCreditResult(CreditResultCommand command) {
      delegate.analyzeCreditResult(command);
    }
}
