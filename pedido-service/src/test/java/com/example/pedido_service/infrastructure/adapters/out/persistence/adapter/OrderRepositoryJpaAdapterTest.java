package com.example.pedido_service.infrastructure.adapters.out.persistence.adapter;

import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.infrastructure.adapters.out.persistence.repository.OrderJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryJpaAdapterTest {

    @Mock
    private OrderJpaRepository orderJpaRepository;

    @InjectMocks
    private OrderRepositoryJpaAdapter adapter;

    @Test
    void shouldReturnTrueWhenAtomicStatusUpdateAffectsOneRow() {
        UUID orderId = UUID.randomUUID();
        when(orderJpaRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED))
                .thenReturn(1);

        boolean updated = adapter.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED);

        assertTrue(updated);
    }

    @Test
    void shouldReturnFalseWhenAtomicStatusUpdateAffectsZeroRows() {
        UUID orderId = UUID.randomUUID();
        when(orderJpaRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED))
                .thenReturn(0);

        boolean updated = adapter.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED);

        assertFalse(updated);
    }
}
