package com.example.pedido_service.domain.ports.in;

import java.util.UUID;

public record CreditResultCommand(
        UUID orderId,
        boolean creditApproved
) {
}
