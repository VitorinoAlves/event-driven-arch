package com.example.pedido_service.domain.ports.out;

import com.example.pedido_service.domain.model.Product;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    Product save(Product product);
    Product update(Product product);
    Optional<Product> findById(UUID id);
}
