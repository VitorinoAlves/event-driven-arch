package com.example.pedido_service.infrastructure.adapters.out.persistence.adapter;

import com.example.pedido_service.domain.exceptions.InsufficientStockException;
import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.ProductEntity;
import com.example.pedido_service.infrastructure.adapters.out.persistence.repository.ProductJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class ProductRepositoryJpaAdapter implements ProductRepository {

    private final ProductJpaRepository productJpaRepository;

    public ProductRepositoryJpaAdapter(ProductJpaRepository productJpaRepository) {
        this.productJpaRepository = productJpaRepository;
    }

    @Override
    @Transactional
    public Product save(Product product) {
        ProductEntity entity = toEntity(product);
        ProductEntity savedEntity = productJpaRepository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    @Transactional
    public void consumeStock(UUID productId, int amount) {
        if (amount <= 0) {
            throw new InvalidProductDataException("Amount to consume must be greater than 0");
        }

        int updatedRows = productJpaRepository.decrementStock(productId, amount);
        if (updatedRows == 0) {
            Integer currentStock = productJpaRepository.findAmountById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            throw new InsufficientStockException(productId, currentStock, amount);
        }
    }

    @Override
    @Transactional
    public void replenishStock(UUID productId, int amount) {
        if (amount <= 0) {
            throw new InvalidProductDataException("Amount to replenish must be greater than 0");
        }

        int updatedRows = productJpaRepository.incrementStock(productId, amount);
        if (updatedRows == 0) {
            throw new ProductNotFoundException(productId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(UUID id) {
        return productJpaRepository.findById(id).map(this::toDomain);
    }

    private Product toDomain(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getAmount(),
                entity.getPrice()
        );
    }

    private ProductEntity toEntity(Product product) {
        if (product == null) {
            return null;
        }
        return ProductEntity.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .amount(product.getAmount())
                .price(product.getPrice())
                .build();
    }
}
