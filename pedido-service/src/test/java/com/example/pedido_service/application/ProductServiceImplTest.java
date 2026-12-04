package com.example.pedido_service.application;

import com.example.pedido_service.domain.exceptions.InsufficientStockException;
import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateProductCommand;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void shouldCreateProductSuccessfully() {
        UUID generatedId = UUID.randomUUID();
        CreateProductCommand command = new CreateProductCommand(
                "Monitor", "4K HDR", 20, new BigDecimal("1200.00")
        );
        Product savedProduct = new Product(generatedId, command.name(), command.description(), command.amount(), command.price());

        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        UUID resultId = productService.createProduct(command);

        assertEquals(generatedId, resultId);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void shouldGetProductSuccessfully() {
        UUID productId = UUID.randomUUID();
        Product product = new Product(productId, "Mouse", "Optical", 15, new BigDecimal("50.00"));

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product result = productService.getProduct(productId);

        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("Mouse", result.getName());
    }

    @Test
    void shouldThrowProductNotFoundExceptionWhenProductDoesNotExist() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProduct(productId));
    }

    @Test
    void shouldConsumeProductStockSuccessfully() {
        UUID productId = UUID.randomUUID();

        productService.consumeProductStock(productId, 3);

        verify(productRepository, times(1)).consumeStock(productId, 3);
    }

    @Test
    void shouldThrowInvalidProductDataExceptionWhenConsumingNonPositiveAmount() {
        UUID productId = UUID.randomUUID();

        assertThrows(InvalidProductDataException.class, () ->
                productService.consumeProductStock(productId, 0)
        );
        assertThrows(InvalidProductDataException.class, () ->
                productService.consumeProductStock(productId, -2)
        );
        verify(productRepository, never()).consumeStock(any(), anyInt());
    }

    @Test
    void shouldPropagateProductNotFoundExceptionWhenConsumingStockForNonExistentProduct() {
        UUID productId = UUID.randomUUID();
        doThrow(new ProductNotFoundException(productId))
                .when(productRepository).consumeStock(productId, 5);

        assertThrows(ProductNotFoundException.class, () ->
                productService.consumeProductStock(productId, 5)
        );
    }

    @Test
    void shouldPropagateInsufficientStockExceptionWhenStockIsNotEnough() {
        UUID productId = UUID.randomUUID();
        doThrow(new InsufficientStockException(productId, 2, 5))
                .when(productRepository).consumeStock(productId, 5);

        assertThrows(InsufficientStockException.class, () ->
                productService.consumeProductStock(productId, 5)
        );
    }

    @Test
    void shouldReplenishProductStockSuccessfully() {
        UUID productId = UUID.randomUUID();

        productService.replenishProductStock(productId, 4);

        verify(productRepository, times(1)).replenishStock(productId, 4);
    }

    @Test
    void shouldThrowInvalidProductDataExceptionWhenReplenishingNonPositiveAmount() {
        UUID productId = UUID.randomUUID();

        assertThrows(InvalidProductDataException.class, () ->
                productService.replenishProductStock(productId, 0)
        );
        assertThrows(InvalidProductDataException.class, () ->
                productService.replenishProductStock(productId, -1)
        );
        verify(productRepository, never()).replenishStock(any(), anyInt());
    }
}
