package com.example.pedido_service.domain.exceptions;

import java.util.UUID;

public class ProductNotFoundException extends DomainException {
    public ProductNotFoundException(UUID productId) {
        super("Product not found with id: " + productId);
    }
}
