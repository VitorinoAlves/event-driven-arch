package com.example.pedido_service.domain.model;

import com.example.pedido_service.domain.exceptions.InvalidProductDataException;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItem(UUID productId,
                        String productName,
                        int quantity,
                        BigDecimal unitPrice
) {
    // Compact constructor for validation (guarantees valid state)
    public OrderItem {
        if (productId == null) {
            throw new InvalidProductDataException("Product ID cannot be null in an order item");
        }
        if (productName == null || productName.isBlank()) {
            throw new InvalidProductDataException("Product name cannot be blank in an order item");
        }
        if (quantity <= 0) {
            throw new InvalidProductDataException("Order item quantity must be greater than 0");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductDataException("Unit price must be greater than 0");
        }
    }

    // Domain behavior: compute item subtotal
    public BigDecimal calculateSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
