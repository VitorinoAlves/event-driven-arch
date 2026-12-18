package com.example.pedido_service.application;

import com.example.pedido_service.domain.exceptions.InsufficientStockException;
import com.example.pedido_service.domain.exceptions.InvalidOrderStateException;
import com.example.pedido_service.domain.exceptions.OrderNotFoundException;
import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderItem;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.domain.ports.out.OrderEventPublisher;
import com.example.pedido_service.domain.ports.out.OrderRepository;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void shouldCreateOrderAndConsumeStockSuccessfully() {
        UUID productId = UUID.randomUUID();
        Product product = new Product(productId, "Mouse", "Optical", 10, new BigDecimal("50.00"));
        CreateOrderCommand command = new CreateOrderCommand(
                "Alice",
                List.of(new CreateOrderCommand.OrderItemCommand(productId, 2))
        );

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(UUID.randomUUID());
            return o;
        });

        Order created = orderService.createOrder(command);

        assertNotNull(created.getId());
        assertEquals(OrderStatus.WAITING_FOR_PAYMENT, created.getOrderStatus());
        assertEquals(1, created.getItems().size());
        verify(productRepository).consumeStock(productId, 2);
        verify(orderRepository).save(any(Order.class));
        verify(orderEventPublisher).sendMessage(created);
    }

    @Test
    void shouldThrowProductNotFoundWhenCreatingOrderWithNonExistentProduct() {
        UUID productId = UUID.randomUUID();
        CreateOrderCommand command = new CreateOrderCommand(
                "Alice",
                List.of(new CreateOrderCommand.OrderItemCommand(productId, 2))
        );

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(command));

        verify(productRepository, never()).consumeStock(any(), anyInt());
        verify(orderRepository, never()).save(any());
        verify(orderEventPublisher, never()).sendMessage(any());
    }

    @Test
    void shouldAbortWithoutManualCompensationWhenLaterItemFailsSoTransactionRollsBack() {
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();
        Product product1 = new Product(p1, "Mouse", "Optical", 10, new BigDecimal("50.00"));
        Product product2 = new Product(p2, "Keyboard", "Mechanical", 1, new BigDecimal("150.00"));

        CreateOrderCommand command = new CreateOrderCommand(
                "Alice",
                List.of(
                        new CreateOrderCommand.OrderItemCommand(p1, 2),
                        new CreateOrderCommand.OrderItemCommand(p2, 5)
                )
        );

        when(productRepository.findById(p1)).thenReturn(Optional.of(product1));
        when(productRepository.findById(p2)).thenReturn(Optional.of(product2));
        doNothing().when(productRepository).consumeStock(p1, 2);
        doThrow(new InsufficientStockException(p2, 1, 5))
                .when(productRepository).consumeStock(p2, 5);

        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(command));

        verify(productRepository).consumeStock(p1, 2);
        verify(productRepository, never()).replenishStock(any(), anyInt());
        verify(orderRepository, never()).save(any());
        verify(orderEventPublisher, never()).sendMessage(any());
    }

    @Test
    void shouldCancelOrderAndReplenishStockWhenAtomicUpdateSucceeds() {
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Order order = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(productId, "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.WAITING_FOR_PAYMENT
        );

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED))
                .thenReturn(true);

        orderService.cancelOrder(orderId);

        verify(orderRepository).updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED);
        verify(productRepository).replenishStock(productId, 2);
    }

    @Test
    void shouldNotReplenishStockWhenConcurrentRequestAlreadyCancelledOrder() {
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Order initialOrder = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(productId, "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.WAITING_FOR_PAYMENT
        );
        Order alreadyCancelled = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(productId, "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.CANCELLED
        );

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(initialOrder))
                .thenReturn(Optional.of(alreadyCancelled));
        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED))
                .thenReturn(false);

        orderService.cancelOrder(orderId);

        verify(productRepository, never()).replenishStock(any(), anyInt());
    }

    @Test
    void shouldThrowInvalidOrderStateWhenCancellingPaidOrder() {
        UUID orderId = UUID.randomUUID();
        Order paidOrder = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(UUID.randomUUID(), "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.PAID
        );

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(paidOrder));

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancelOrder(orderId));

        verify(orderRepository, never()).updateStatusIfCurrent(any(), any(), any());
        verify(productRepository, never()).replenishStock(any(), anyInt());
    }

    @Test
    void shouldThrowInvalidOrderStateWhenOrderConcurrentlyBecamePaidBeforeCancellation() {
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Order initialOrder = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(productId, "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.WAITING_FOR_PAYMENT
        );
        Order paidOrder = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(productId, "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.PAID
        );

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(initialOrder))
                .thenReturn(Optional.of(paidOrder));
        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED))
                .thenReturn(false);

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancelOrder(orderId));

        verify(productRepository, never()).replenishStock(any(), anyInt());
    }

    @Test
    void shouldThrowOrderNotFoundWhenGettingNonExistentOrder() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrder(orderId));
    }

    @Test
    void shouldMarkOrderAsPaidWhenCreditIsApproved() {
        UUID orderId = UUID.randomUUID();
        CreditResultCommand command = new CreditResultCommand(orderId, true);

        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.PAID))
                .thenReturn(true);

        orderService.analyzeCreditResult(command);

        verify(orderRepository).updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.PAID);
        verify(orderRepository, never()).findById(any());
        verify(productRepository, never()).replenishStock(any(), anyInt());
    }

    @Test
    void shouldBeIdempotentWhenCreditApprovedForAlreadyPaidOrder() {
        UUID orderId = UUID.randomUUID();
        Order paidOrder = new Order(orderId, "Alice", List.of(), OrderStatus.PAID);
        CreditResultCommand command = new CreditResultCommand(orderId, true);

        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.PAID))
                .thenReturn(false);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(paidOrder));

        assertDoesNotThrow(() -> orderService.analyzeCreditResult(command));
        verify(orderRepository).findById(orderId);
    }

    @Test
    void shouldThrowInvalidOrderStateWhenCreditApprovedForCancelledOrder() {
        UUID orderId = UUID.randomUUID();
        Order cancelledOrder = new Order(orderId, "Alice", List.of(), OrderStatus.CANCELLED);
        CreditResultCommand command = new CreditResultCommand(orderId, true);

        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.PAID))
                .thenReturn(false);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(cancelledOrder));

        assertThrows(InvalidOrderStateException.class, () -> orderService.analyzeCreditResult(command));
    }

    @Test
    void shouldThrowOrderNotFoundWhenCreditApprovedForMissingOrder() {
        UUID orderId = UUID.randomUUID();
        CreditResultCommand command = new CreditResultCommand(orderId, true);

        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.PAID))
                .thenReturn(false);
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.analyzeCreditResult(command));
    }

    @Test
    void shouldCancelOrderAndReplenishStockWhenCreditIsRejected() {
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Order order = new Order(
                orderId,
                "Alice",
                List.of(new OrderItem(productId, "Mouse", 2, new BigDecimal("50.00"))),
                OrderStatus.WAITING_FOR_PAYMENT
        );
        CreditResultCommand command = new CreditResultCommand(orderId, false);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED))
                .thenReturn(true);

        orderService.analyzeCreditResult(command);

        verify(orderRepository).updateStatusIfCurrent(orderId, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED);
        verify(productRepository).replenishStock(productId, 2);
    }

    @Test
    void shouldThrowIllegalArgumentWhenCreditResultCommandOrOrderIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> orderService.analyzeCreditResult(null));
        assertThrows(IllegalArgumentException.class,
                () -> orderService.analyzeCreditResult(new CreditResultCommand(null, true)));
    }
}
