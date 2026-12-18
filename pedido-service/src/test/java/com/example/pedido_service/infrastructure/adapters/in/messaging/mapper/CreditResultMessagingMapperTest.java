package com.example.pedido_service.infrastructure.adapters.in.messaging.mapper;

import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.infrastructure.adapters.in.messaging.dto.CreditResultEventDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CreditResultMessagingMapperTest {

    private final CreditResultMessagingMapper mapper = new CreditResultMessagingMapper();

    @Test
    void shouldMapValidEventDtoToCommand() {
        UUID orderId = UUID.randomUUID();
        CreditResultEventDto dto = new CreditResultEventDto(orderId, "Alice", new BigDecimal("100.00"), true);

        CreditResultCommand command = mapper.eventToCommand(dto);

        assertEquals(orderId, command.orderId());
        assertTrue(command.creditApproved());
    }

    @Test
    void shouldThrowIllegalArgumentWhenDtoOrRequiredFieldsAreNull() {
        assertThrows(IllegalArgumentException.class, () -> mapper.eventToCommand(null));
        assertThrows(IllegalArgumentException.class, () -> mapper.eventToCommand(
                new CreditResultEventDto(null, "Alice", new BigDecimal("100.00"), true)));
        assertThrows(IllegalArgumentException.class, () -> mapper.eventToCommand(
                new CreditResultEventDto(UUID.randomUUID(), "Alice", new BigDecimal("100.00"), null)));
    }
}
