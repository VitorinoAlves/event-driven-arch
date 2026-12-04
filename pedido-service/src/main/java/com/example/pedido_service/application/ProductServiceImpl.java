package com.example.pedido_service.application;

import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateProductCommand;
import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.domain.ports.out.ProductRepository;

import java.util.UUID;

public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public UUID createProduct(CreateProductCommand command) {
        Product product = new Product(command.name(), command.description(), command.amount(), command.price());
        return productRepository.save(product).getId();
    }

    @Override
    public Product getProduct(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    public void consumeProductStock(UUID productId, int amount) {
        if (amount <= 0) {
            throw new InvalidProductDataException("Amount to consume must be greater than 0");
        }
        productRepository.consumeStock(productId, amount);
    }

    @Override
    public void replenishProductStock(UUID productId, int amount) {
        if (amount <= 0) {
            throw new InvalidProductDataException("Amount to replenish must be greater than 0");
        }
        productRepository.replenishStock(productId, amount);
    }
}
