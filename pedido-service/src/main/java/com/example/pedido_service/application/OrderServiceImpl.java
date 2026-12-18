package com.example.pedido_service.application;

import com.example.pedido_service.domain.exceptions.InvalidOrderStateException;
import com.example.pedido_service.domain.exceptions.OrderNotFoundException;
import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderItem;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.domain.ports.out.OrderEventPublisher;
import com.example.pedido_service.domain.ports.out.OrderRepository;
import com.example.pedido_service.domain.ports.out.ProductRepository;

import java.util.UUID;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository, OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        Order order = new Order(command.client(), OrderStatus.WAITING_FOR_PAYMENT);

        for (CreateOrderCommand.OrderItemCommand itemCmd : command.items()) {
            Product product = productRepository.findById(itemCmd.productId())
                    .orElseThrow(() -> new ProductNotFoundException(itemCmd.productId()));
            order.addItem(product, itemCmd.quantity());
            productRepository.consumeStock(product.getId(), itemCmd.quantity());
        }

        Order createdOrder = orderRepository.save(order);
        orderEventPublisher.sendMessage(createdOrder);
        return createdOrder;
    }

    @Override
    public Order getOrder(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public void cancelOrder(UUID id) {
        Order order = getOrder(id);

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            return;
        }

        if (order.getOrderStatus() != OrderStatus.WAITING_FOR_PAYMENT) {
            throw new InvalidOrderStateException(
                    "Order " + id + " cannot be cancelled in status " + order.getOrderStatus()
            );
        }

        boolean cancelled = orderRepository.updateStatusIfCurrent(
                id, OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.CANCELLED
        );

        if (!cancelled) {
            Order currentOrder = getOrder(id);
            if (currentOrder.getOrderStatus() == OrderStatus.CANCELLED) {
                return;
            }
            throw new InvalidOrderStateException(
                    "Order " + id + " cannot be cancelled in status " + currentOrder.getOrderStatus()
            );
        }

        for (OrderItem item : order.getItems()) {
            productRepository.replenishStock(item.productId(), item.quantity());
        }
    }

    @Override
    public void analyzeCreditResult(CreditResultCommand command) {
        if (command == null || command.orderId() == null) {
            throw new IllegalArgumentException("CreditResultCommand and orderId must not be null");
        }

        if (command.creditApproved()) {
            boolean orderUpdated = orderRepository.updateStatusIfCurrent(
                    command.orderId(), OrderStatus.WAITING_FOR_PAYMENT, OrderStatus.PAID
            );
            if (!orderUpdated) {
                Order currentOrder = getOrder(command.orderId());
                if (currentOrder.getOrderStatus() == OrderStatus.PAID) {
                    return;
                }
                throw new InvalidOrderStateException(
                        "Order " + command.orderId() + " cannot be marked as PAID in status " + currentOrder.getOrderStatus()
                );
            }
        } else {
            cancelOrder(command.orderId());
        }
    }
}
