package com.example.pedido_service.domain.ports.out;

import com.example.pedido_service.domain.model.Product;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(UUID id);
    void consumeStock(UUID productId, int amount);
    void replenishStock(UUID productId, int amount);
}
