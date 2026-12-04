package com.example.pedido_service.domain.model;

import com.example.pedido_service.domain.exceptions.InvalidOrderStateException;
import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private UUID id;
    private String client;
    private List<OrderItem> items = new ArrayList<>();
    private OrderStatus orderStatus;

    public Order(UUID id, String client, OrderStatus orderStatus) {
        this.id = id;
        this.client = client;
        this.orderStatus = orderStatus;
        this.items = new ArrayList<>();
    }

    public Order(String client, OrderStatus orderStatus) {
        this(null, client, orderStatus);
    }

    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new InvalidProductDataException("Product cannot be null");
        }
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        OrderItem item = new OrderItem(
                product.getId(),
                product.getName(),
                quantity,
                product.getPrice()
        );
        this.items.add(item);
    }

    public BigDecimal calculateTotal() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream().map(OrderItem::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Defensive copy to prevent external mutation
    public List<OrderItem> getItems() {
        if (items == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(items);
    }

    public void markAsPaid() {
        if (this.orderStatus != OrderStatus.WAITING_FOR_PAYMENT) {
            throw new InvalidOrderStateException("Order is not waiting for payment");
        }
        this.orderStatus = OrderStatus.PAID;
    }

    public void cancel() {
        if (this.orderStatus != OrderStatus.WAITING_FOR_PAYMENT) {
            throw new InvalidOrderStateException("Order can not be cancelled");
        }
        this.orderStatus = OrderStatus.CANCELLED;
    }
}
