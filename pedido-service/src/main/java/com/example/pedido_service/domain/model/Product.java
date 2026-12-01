package com.example.pedido_service.domain.model;

import com.example.pedido_service.domain.exceptions.InsufficientStockException;
import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
public class Product {
    private UUID id;
    private String name;
    private String description;
    private int amount;
    private BigDecimal price;

    public Product(UUID id, String name, String description, int amount, BigDecimal price) {
        validate(name, amount, price);
        this.id = id;
        this.name = name;
        this.description = description;
        this.amount = amount;
        this.price = price;
    }

    public Product(String name, String description, int amount, BigDecimal price) {
        this(null, name, description, amount, price);
    }

    private void validate(String name, int amount, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new InvalidProductDataException("Product name cannot be null or blank");
        }
        if (amount < 0) {
            throw new InvalidProductDataException("Product stock must be greater than or equal to 0");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductDataException("Product price must be greater than 0");
        }
    }

    public void consumeStock(int amount) {
        if (amount <= 0) {
            throw new InvalidProductDataException("Amount to consume must be greater than 0");
        }
        if (amount > this.amount) {
            throw new InsufficientStockException(this.id, this.amount, amount);
        }
        this.amount -= amount;
    }

    public void replenishStock(int amount) {
        if (amount <= 0) {
            throw new InvalidProductDataException("Amount to replenish must be greater than 0");
        }
        this.amount += amount;
    }


}
