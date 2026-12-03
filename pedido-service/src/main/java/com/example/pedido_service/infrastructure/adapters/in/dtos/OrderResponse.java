package com.example.pedido_service.infrastructure.adapters.in.dtos;



import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OrderResponse(UUID id, String client, String orderStatus, List<OrderResponse.OrderItemResponse> items, BigDecimal totalPrice) {

    public record OrderItemResponse(
            UUID productId,
            String productName,
            int quantity,
            BigDecimal subTotal
    ) { }
}
