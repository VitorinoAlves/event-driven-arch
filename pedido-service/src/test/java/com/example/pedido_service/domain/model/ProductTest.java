package com.example.pedido_service.domain.model;

import com.example.pedido_service.domain.exceptions.InsufficientStockException;
import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void shouldCreateProductSuccessfully() {
        Product product = new Product("Mouse", "Optical mouse", 10, new BigDecimal("49.90"));
        assertNotNull(product);
        assertEquals("Mouse", product.getName());
        assertEquals("Optical mouse", product.getDescription());
        assertEquals(10, product.getAmount());
        assertEquals(new BigDecimal("49.90"), product.getPrice());
        assertNull(product.getId());
    }

    @Test
    void shouldCreateProductWithIdSuccessfully() {
        UUID id = UUID.randomUUID();
        Product product = new Product(id, "Keyboard", "Mechanical keyboard", 0, new BigDecimal("150.00"));
        assertNotNull(product);
        assertEquals(id, product.getId());
        assertEquals("Keyboard", product.getName());
        assertEquals(0, product.getAmount());
        assertEquals(new BigDecimal("150.00"), product.getPrice());
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        InvalidProductDataException exception = assertThrows(InvalidProductDataException.class, () ->
                new Product(null, "Description", 5, new BigDecimal("10.00"))
        );
        assertEquals("Product name cannot be null or blank", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        InvalidProductDataException exception = assertThrows(InvalidProductDataException.class, () ->
                new Product("   ", "Description", 5, new BigDecimal("10.00"))
        );
        assertEquals("Product name cannot be null or blank", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenStockIsNegative() {
        InvalidProductDataException exception = assertThrows(InvalidProductDataException.class, () ->
                new Product("Monitor", "4K monitor", -1, new BigDecimal("1200.00"))
        );
        assertEquals("Product stock must be greater than or equal to 0", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPriceIsNull() {
        InvalidProductDataException exception = assertThrows(InvalidProductDataException.class, () ->
                new Product("Monitor", "4K monitor", 5, null)
        );
        assertEquals("Product price must be greater than 0", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPriceIsZero() {
        InvalidProductDataException exception = assertThrows(InvalidProductDataException.class, () ->
                new Product("Monitor", "4K monitor", 5, BigDecimal.ZERO)
        );
        assertEquals("Product price must be greater than 0", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPriceIsNegative() {
        InvalidProductDataException exception = assertThrows(InvalidProductDataException.class, () ->
                new Product("Monitor", "4K monitor", 5, new BigDecimal("-10.00"))
        );
        assertEquals("Product price must be greater than 0", exception.getMessage());
    }

    @Test
    void shouldConsumeStockSuccessfully() {
        Product product = new Product("Mouse", "Optical mouse", 10, new BigDecimal("50.00"));
        product.consumeStock(4);
        assertEquals(6, product.getAmount());
    }

    @Test
    void shouldThrowInsufficientStockExceptionWhenConsumingMoreThanAvailable() {
        UUID id = UUID.randomUUID();
        Product product = new Product(id, "Mouse", "Optical mouse", 5, new BigDecimal("50.00"));

        InsufficientStockException exception = assertThrows(InsufficientStockException.class, () ->
                product.consumeStock(10)
        );

        assertEquals(id, exception.getProductId());
        assertEquals(5, exception.getCurrentStock());
        assertEquals(10, exception.getRequestedAmount());
    }

    @Test
    void shouldThrowExceptionWhenConsumingZeroOrNegativeStock() {
        Product product = new Product("Mouse", "Optical mouse", 10, new BigDecimal("50.00"));

        InvalidProductDataException exZero = assertThrows(InvalidProductDataException.class, () ->
                product.consumeStock(0)
        );
        assertEquals("Amount to consume must be greater than 0", exZero.getMessage());

        InvalidProductDataException exNegative = assertThrows(InvalidProductDataException.class, () ->
                product.consumeStock(-5)
        );
        assertEquals("Amount to consume must be greater than 0", exNegative.getMessage());
    }

    @Test
    void shouldReplenishStockSuccessfully() {
        Product product = new Product("Mouse", "Optical mouse", 5, new BigDecimal("50.00"));
        product.replenishStock(10);
        assertEquals(15, product.getAmount());
    }

    @Test
    void shouldThrowExceptionWhenReplenishingZeroOrNegativeStock() {
        Product product = new Product("Mouse", "Optical mouse", 5, new BigDecimal("50.00"));

        InvalidProductDataException exZero = assertThrows(InvalidProductDataException.class, () ->
                product.replenishStock(0)
        );
        assertEquals("Amount to replenish must be greater than 0", exZero.getMessage());

        InvalidProductDataException exNegative = assertThrows(InvalidProductDataException.class, () ->
                product.replenishStock(-5)
        );
        assertEquals("Amount to replenish must be greater than 0", exNegative.getMessage());
    }
}
