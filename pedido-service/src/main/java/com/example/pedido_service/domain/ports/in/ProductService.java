package com.example.pedido_service.domain.ports.in;

import com.example.pedido_service.domain.model.Product;

import java.math.BigDecimal;
import java.util.UUID;

public interface ProductService {
    UUID createProduct(CreateProductCommand command);
    Product getProduct(UUID id);
    void consumeProductStock(UUID productId, int amount);
    void replenishProductStock(UUID productId, int amount);
}
