package com.example.pedido_service.domain.model;

import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void shouldCreateOrderWithEmptyItemsList() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, "John Doe", OrderStatus.WAITING_FOR_PAYMENT);

        assertEquals(orderId, order.getId());
        assertEquals("John Doe", order.getClient());
        assertEquals(OrderStatus.WAITING_FOR_PAYMENT, order.getOrderStatus());
        assertTrue(order.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, order.calculateTotal());
    }

    @Test
    void shouldAddItemAndCalculateTotalCorrectly() {
        Order order = new Order(UUID.randomUUID(), "Alice", OrderStatus.WAITING_FOR_PAYMENT);

        Product mouse = new Product(UUID.randomUUID(), "Mouse", "Optical mouse", 50, new BigDecimal("49.90"));
        Product keyboard = new Product(UUID.randomUUID(), "Keyboard", "Mechanical keyboard", 30, new BigDecimal("150.00"));

        order.addItem(mouse, 2);      // 2 * 49.90 = 99.80
        order.addItem(keyboard, 1);   // 1 * 150.00 = 150.00

        assertEquals(2, order.getItems().size());
        assertEquals(new BigDecimal("249.80"), order.calculateTotal());
    }

    @Test
    void shouldFreezeProductPriceAtTimeOfOrder() {
        // Given a product with an initial price
        UUID productId = UUID.randomUUID();
        Product product = new Product(productId, "Monitor", "4K Monitor", 10, new BigDecimal("1000.00"));

        Order order = new Order(UUID.randomUUID(), "Bob", OrderStatus.WAITING_FOR_PAYMENT);
        order.addItem(product, 1);

        // When the original product's price later increases in the catalog
        product.setPrice(new BigDecimal("1500.00"));
        product.setName("Updated Monitor Name");

        // Then the OrderItem snapshot inside the order remains untouched
        OrderItem orderItem = order.getItems().get(0);
        assertEquals(new BigDecimal("1000.00"), orderItem.unitPrice());
        assertEquals("Monitor", orderItem.productName());
        assertEquals(new BigDecimal("1000.00"), order.calculateTotal());
    }

    @Test
    void shouldReturnUnmodifiableItemsList() {
        Order order = new Order(UUID.randomUUID(), "Charlie", OrderStatus.WAITING_FOR_PAYMENT);
        Product product = new Product(UUID.randomUUID(), "Headphones", "Wireless", 10, new BigDecimal("80.00"));
        order.addItem(product, 1);

        List<OrderItem> items = order.getItems();
        assertThrows(UnsupportedOperationException.class, () ->
                items.add(new OrderItem(UUID.randomUUID(), "Fake", 1, BigDecimal.TEN))
        );
    }

    @Test
    void shouldThrowExceptionWhenAddingNullProduct() {
        Order order = new Order(UUID.randomUUID(), "David", OrderStatus.WAITING_FOR_PAYMENT);

        InvalidProductDataException ex = assertThrows(InvalidProductDataException.class, () ->
                order.addItem(null, 2)
        );
        assertEquals("Product cannot be null", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenAddingProductWithInvalidQuantity() {
        Order order = new Order(UUID.randomUUID(), "Eve", OrderStatus.WAITING_FOR_PAYMENT);
        Product product = new Product(UUID.randomUUID(), "USB Cable", "Type-C", 100, new BigDecimal("15.00"));

        assertThrows(InvalidProductDataException.class, () -> order.addItem(product, 0));
        assertThrows(InvalidProductDataException.class, () -> order.addItem(product, -3));
    }

    @Test
    void shouldUpdateStatusOnMarkAsPaidAndCancel() {
        Order order = new Order(UUID.randomUUID(), "Frank", OrderStatus.WAITING_FOR_PAYMENT);

        order.markAsPaid();
        assertEquals(OrderStatus.PAID, order.getOrderStatus());

        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    }
}
