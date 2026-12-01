package com.example.pedido_service.domain.exceptions;

import lombok.Getter;

import java.util.UUID;

@Getter
public class InsufficientStockException extends DomainException {
    private final UUID productId;
    private final int currentStock;
    private final int requestedAmount;

    public InsufficientStockException(UUID productId, int currentStock, int requestedAmount) {
        super(String.format("Insufficient stock for product %s. Available: %d, Requested: %d",
                productId, currentStock, requestedAmount));
        this.productId = productId;
        this.currentStock = currentStock;
        this.requestedAmount = requestedAmount;
    }

}
