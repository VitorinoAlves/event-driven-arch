package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionalOrderServiceTest {

    @Mock
    private OrderService delegate;

    @InjectMocks
    private TransactionalOrderService transactionalOrderService;

    @Test
    void shouldDelegateCreateOrder() {
        CreateOrderCommand command = new CreateOrderCommand("Alice", List.of());
        Order expected = new Order(UUID.randomUUID(), "Alice", OrderStatus.WAITING_FOR_PAYMENT);
        when(delegate.createOrder(command)).thenReturn(expected);

        Order result = transactionalOrderService.createOrder(command);

        assertSame(expected, result);
        verify(delegate).createOrder(command);
    }

    @Test
    void shouldDelegateGetOrder() {
        UUID orderId = UUID.randomUUID();
        Order expected = new Order(orderId, "Alice", OrderStatus.WAITING_FOR_PAYMENT);
        when(delegate.getOrder(orderId)).thenReturn(expected);

        Order result = transactionalOrderService.getOrder(orderId);

        assertSame(expected, result);
        verify(delegate).getOrder(orderId);
    }

    @Test
    void shouldDelegateCancelOrder() {
        UUID orderId = UUID.randomUUID();

        transactionalOrderService.cancelOrder(orderId);

        verify(delegate).cancelOrder(orderId);
    }

    @Test
    void shouldDelegateAnalyzeCreditResult() {
        CreditResultCommand command = new CreditResultCommand(UUID.randomUUID(), true);

        transactionalOrderService.analyzeCreditResult(command);

        verify(delegate).analyzeCreditResult(command);
    }

    @Test
    void shouldDeclareExpectedTransactionalBoundaries() throws NoSuchMethodException {
        Method createMethod = TransactionalOrderService.class.getMethod("createOrder", CreateOrderCommand.class);
        Method getMethod = TransactionalOrderService.class.getMethod("getOrder", UUID.class);
        Method cancelMethod = TransactionalOrderService.class.getMethod("cancelOrder", UUID.class);
        Method analyzeCreditMethod = TransactionalOrderService.class.getMethod("analyzeCreditResult", CreditResultCommand.class);

        Transactional createTx = createMethod.getAnnotation(Transactional.class);
        Transactional getTx = getMethod.getAnnotation(Transactional.class);
        Transactional cancelTx = cancelMethod.getAnnotation(Transactional.class);
        Transactional analyzeCreditTx = analyzeCreditMethod.getAnnotation(Transactional.class);

        assertNotNull(createTx);
        assertFalse(createTx.readOnly());
        assertNotNull(getTx);
        assertTrue(getTx.readOnly());
        assertNotNull(cancelTx);
        assertFalse(cancelTx.readOnly());
        assertNotNull(analyzeCreditTx);
        assertFalse(analyzeCreditTx.readOnly());
    }
}
