package com.example.pedido_service.infrastructure.adapters.in.rest.mapper;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.infrastructure.adapters.in.dtos.CreateOrderRequest;
import com.example.pedido_service.infrastructure.adapters.in.dtos.OrderResponse;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class OrderRestMapper {
    public CreateOrderCommand requestToCommand(CreateOrderRequest request) {
        List<CreateOrderCommand.OrderItemCommand> itemCommand = request.items() == null
            ? Collections.emptyList()
            : request.items().stream().map(orderItemRequest ->
                new CreateOrderCommand.OrderItemCommand(orderItemRequest.productId(), orderItemRequest.quantity())).toList();
        return new CreateOrderCommand(request.client(), itemCommand);
    }

    public OrderResponse domainToResponse(Order createdOrder) {
        List<OrderResponse.OrderItemResponse> orderItemResponsesList = createdOrder.getItems().stream().map(orderItem ->
                new OrderResponse.OrderItemResponse(orderItem.productId(), orderItem.productName(), orderItem.quantity(), orderItem.calculateSubtotal())).toList();

        return new OrderResponse(
                createdOrder.getId(),
                createdOrder.getClient(),
                createdOrder.getOrderStatus().name(),
                orderItemResponsesList,
                createdOrder.calculateTotal()
        );
    }
}
