package com.example.pedido_service.infrastructure.adapters.out.persistence.adapter;

import com.example.pedido_service.domain.exceptions.InsufficientStockException;
import com.example.pedido_service.domain.exceptions.InvalidProductDataException;
import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.infrastructure.adapters.out.persistence.repository.ProductJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryJpaAdapterTest {

    @Mock
    private ProductJpaRepository productJpaRepository;

    @InjectMocks
    private ProductRepositoryJpaAdapter adapter;

    @Test
    void shouldConsumeStockAtomicallyWhenSufficientStockExists() {
        UUID productId = UUID.randomUUID();
        when(productJpaRepository.decrementStock(productId, 3)).thenReturn(1);

        adapter.consumeStock(productId, 3);

        verify(productJpaRepository, times(1)).decrementStock(productId, 3);
        verify(productJpaRepository, never()).findAmountById(any());
    }

    @Test
    void shouldThrowInsufficientStockWhenDecrementUpdatesZeroRowsAndProductExists() {
        UUID productId = UUID.randomUUID();
        when(productJpaRepository.decrementStock(productId, 5)).thenReturn(0);
        when(productJpaRepository.findAmountById(productId)).thenReturn(Optional.of(2));

        InsufficientStockException ex = assertThrows(InsufficientStockException.class, () ->
                adapter.consumeStock(productId, 5)
        );

        assertEquals(productId, ex.getProductId());
        assertEquals(2, ex.getCurrentStock());
        assertEquals(5, ex.getRequestedAmount());
    }

    @Test
    void shouldThrowProductNotFoundWhenDecrementUpdatesZeroRowsAndProductDoesNotExist() {
        UUID productId = UUID.randomUUID();
        when(productJpaRepository.decrementStock(productId, 5)).thenReturn(0);
        when(productJpaRepository.findAmountById(productId)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () ->
                adapter.consumeStock(productId, 5)
        );
    }

    @Test
    void shouldThrowInvalidProductDataWhenConsumingNonPositiveAmount() {
        UUID productId = UUID.randomUUID();

        assertThrows(InvalidProductDataException.class, () -> adapter.consumeStock(productId, 0));
        verify(productJpaRepository, never()).decrementStock(any(), anyInt());
    }

    @Test
    void shouldReplenishStockAtomically() {
        UUID productId = UUID.randomUUID();
        when(productJpaRepository.incrementStock(productId, 4)).thenReturn(1);

        adapter.replenishStock(productId, 4);

        verify(productJpaRepository, times(1)).incrementStock(productId, 4);
    }

    @Test
    void shouldThrowProductNotFoundWhenReplenishUpdatesZeroRows() {
        UUID productId = UUID.randomUUID();
        when(productJpaRepository.incrementStock(productId, 4)).thenReturn(0);

        assertThrows(ProductNotFoundException.class, () ->
                adapter.replenishStock(productId, 4)
        );
    }

    @Test
    void shouldThrowInvalidProductDataWhenReplenishingNonPositiveAmount() {
        UUID productId = UUID.randomUUID();

        assertThrows(InvalidProductDataException.class, () -> adapter.replenishStock(productId, -3));
        verify(productJpaRepository, never()).incrementStock(any(), anyInt());
    }
}
