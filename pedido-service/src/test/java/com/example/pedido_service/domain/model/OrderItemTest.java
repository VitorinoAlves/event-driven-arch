package com.example.pedido_service.domain.model;

import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void shouldCreateOrderItemSuccessfully() {
        UUID productId = UUID.randomUUID();
        OrderItem item = new OrderItem(productId, "Keyboard", 2, new BigDecimal("150.00"));

        assertEquals(productId, item.productId());
        assertEquals("Keyboard", item.productName());
        assertEquals(2, item.quantity());
        assertEquals(new BigDecimal("150.00"), item.unitPrice());
    }

    @Test
    void shouldCalculateSubtotalCorrectly() {
        UUID productId = UUID.randomUUID();
        OrderItem item = new OrderItem(productId, "Mouse", 3, new BigDecimal("49.90"));

        BigDecimal expectedSubtotal = new BigDecimal("149.70");
        assertEquals(expectedSubtotal, item.calculateSubtotal());
    }

    @Test
    void shouldBeEqualWhenAllFieldsAreEqual() {
        UUID productId = UUID.randomUUID();
        OrderItem item1 = new OrderItem(productId, "Headset", 1, new BigDecimal("200.00"));
        OrderItem item2 = new OrderItem(productId, "Headset", 1, new BigDecimal("200.00"));

        assertEquals(item1, item2);
        assertEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    void shouldThrowExceptionWhenProductIdIsNull() {
        InvalidProductDataException ex = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(null, "Keyboard", 1, new BigDecimal("100.00"))
        );
        assertEquals("Product ID cannot be null in an order item", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenProductNameIsNull() {
        InvalidProductDataException ex = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(UUID.randomUUID(), null, 1, new BigDecimal("100.00"))
        );
        assertEquals("Product name cannot be blank in an order item", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenProductNameIsBlank() {
        InvalidProductDataException ex = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(UUID.randomUUID(), "   ", 1, new BigDecimal("100.00"))
        );
        assertEquals("Product name cannot be blank in an order item", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsZeroOrNegative() {
        UUID productId = UUID.randomUUID();

        InvalidProductDataException exZero = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(productId, "Keyboard", 0, new BigDecimal("100.00"))
        );
        assertEquals("Order item quantity must be greater than 0", exZero.getMessage());

        InvalidProductDataException exNegative = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(productId, "Keyboard", -2, new BigDecimal("100.00"))
        );
        assertEquals("Order item quantity must be greater than 0", exNegative.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenUnitPriceIsNull() {
        InvalidProductDataException ex = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(UUID.randomUUID(), "Keyboard", 1, null)
        );
        assertEquals("Unit price must be greater than 0", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenUnitPriceIsZeroOrNegative() {
        UUID productId = UUID.randomUUID();

        InvalidProductDataException exZero = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(productId, "Keyboard", 1, BigDecimal.ZERO)
        );
        assertEquals("Unit price must be greater than 0", exZero.getMessage());

        InvalidProductDataException exNegative = assertThrows(InvalidProductDataException.class, () ->
                new OrderItem(productId, "Keyboard", 1, new BigDecimal("-50.00"))
        );
        assertEquals("Unit price must be greater than 0", exNegative.getMessage());
    }
}
