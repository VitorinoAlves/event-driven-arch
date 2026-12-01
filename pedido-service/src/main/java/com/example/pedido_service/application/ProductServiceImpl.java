package com.example.pedido_service.application;

import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateProductCommand;
import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.domain.ports.out.ProductRepository;

import java.math.BigDecimal;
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
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        product.consumeStock(amount);

        productRepository.update(product);
    }

    @Override
    public void replenishProductStock(UUID productId, int amount) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        product.replenishStock(amount);

        productRepository.update(product);
    }
}
