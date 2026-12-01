package com.example.pedido_service.infrastructure.adapters.out.persistence.adapter;

import com.example.pedido_service.infrastructure.adapters.out.persistence.entity.ProductEntity;
import com.example.pedido_service.infrastructure.adapters.out.persistence.repository.ProductJpaRepository;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    public Product update(Product product) {
        ProductEntity existing = productJpaRepository.findById(product.getId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + product.getId()));

        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setAmount(product.getAmount());
        existing.setPrice(product.getPrice());

        ProductEntity updated = productJpaRepository.save(existing);
        return toDomain(updated);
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
