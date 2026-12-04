package com.example.pedido_service.infrastructure.adapters.out.persistence.adapter;

import com.example.pedido_service.domain.exceptions.OrderNotFoundException;
import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderItem;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.domain.ports.out.OrderRepository;
import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.OrderEntity;
import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.OrderItemEntity;
import com.example.pedido_service.infrastructure.adapters.out.persistence.repository.OrderJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class OrderRepositoryJpaAdapter implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryJpaAdapter(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }


    @Override
    @Transactional
    public Order save(Order order) {
        if (order.getId() == null) {
           OrderEntity newEntity = toEntity(order);
           return toDomain(orderJpaRepository.save(newEntity));
        }

        OrderEntity existingOrder = orderJpaRepository.findWithItemsById(order.getId())
                .orElseThrow(() -> new OrderNotFoundException(order.getId()));

        existingOrder.setOrderStatus(order.getOrderStatus());

        return toDomain(orderJpaRepository.save(existingOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID id) {
        return orderJpaRepository.findWithItemsById(id).map(this::toDomain);
    }

    @Override
    @Transactional
    public boolean updateStatusIfCurrent(UUID orderId, OrderStatus expectedStatus, OrderStatus targetStatus) {
        return orderJpaRepository.updateStatusIfCurrent(orderId, expectedStatus, targetStatus) > 0;
    }

    private Order toDomain(OrderEntity entity) {
        if (entity == null) {
            return null;
        }

        List<OrderItem> orderItemList = entity.getItems().stream().map(entityItem ->
                new OrderItem(
                        entityItem.getProductId(),
                        entityItem.getProductName(),
                        entityItem.getQuantity(),
                        entityItem.getUnitPrice()))
                .toList();

        return new Order(
                entity.getId(),
                entity.getClient(),
                orderItemList,
                entity.getOrderStatus()
        );
    }

    private OrderEntity toEntity(Order order) {
        if (order == null) {
            return null;
        }

        OrderEntity orderEntity = OrderEntity.builder()
                .id(order.getId())
                .client(order.getClient())
                .orderStatus(order.getOrderStatus())
                .build();

        order.getItems().forEach(orderItem -> {
            OrderItemEntity itemEntity = OrderItemEntity.builder()
                    .productId(orderItem.productId())
                    .productName(orderItem.productName())
                    .quantity(orderItem.quantity())
                    .unitPrice(orderItem.unitPrice())
                    .build();

            orderEntity.addItem(itemEntity);
        });

        return orderEntity;
    }
}
