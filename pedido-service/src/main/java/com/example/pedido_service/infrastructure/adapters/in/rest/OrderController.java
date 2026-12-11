package com.example.pedido_service.infrastructure.adapters.in.rest;

import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.infrastructure.adapters.in.dtos.CreateOrderRequest;
import com.example.pedido_service.infrastructure.adapters.in.dtos.OrderResponse;
import com.example.pedido_service.infrastructure.adapters.in.rest.mapper.OrderRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderRestMapper mapper;


    public OrderController(OrderService orderService, OrderRestMapper mapper) {
        this.orderService = orderService;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        CreateOrderCommand command = mapper.requestToCommand(request);
        Order createdOrder = orderService.createOrder(command);
        OrderResponse orderResponse = mapper.domainToResponse(createdOrder);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdOrder.getId())
                .toUri();

        return ResponseEntity.created(location).body(orderResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable("id") UUID id) {
        Order order = orderService.getOrder(id);
        OrderResponse orderResponse = mapper.domainToResponse(order);
        return ResponseEntity.ok(orderResponse);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable("id") UUID id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }


}
