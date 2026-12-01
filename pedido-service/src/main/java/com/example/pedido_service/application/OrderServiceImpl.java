package com.example.pedido_service.application;

import com.example.pedido_service.domain.exceptions.OrderNotFoundException;
import com.example.pedido_service.domain.model.Order;
import com.example.pedido_service.domain.model.OrderItem;
import com.example.pedido_service.domain.model.OrderStatus;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateOrderCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.domain.ports.out.OrderRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderServiceImpl(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    @Override
    public UUID createOrder(CreateOrderCommand command) {
        Order order = new Order(command.client(), OrderStatus.WAITING_FOR_PAYMENT);
        List<CreateOrderCommand.OrderItemCommand> consumedItems = new ArrayList<>();

        try {
            for (CreateOrderCommand.OrderItemCommand itemCmd : command.items()){
                Product product = productService.getProduct(itemCmd.productId());
                productService.consumeProductStock(product.getId(), itemCmd.quantity());
                consumedItems.add(itemCmd);
                order.addItem(product, itemCmd.quantity());
            }
            Order savedOrder = orderRepository.save(order);
            return savedOrder.getId();
        } catch (Exception e) {
            for (CreateOrderCommand.OrderItemCommand consumed : consumedItems) {
                productService.replenishProductStock(consumed.productId(), consumed.quantity());
            }

            throw e;
        }
    }

    @Override
    public Order getOrder(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public void cancelOrder(UUID id) {
        Order order = getOrder(id);

        if(order.getOrderStatus() != OrderStatus.CANCELLED) {
            for(OrderItem item : order.getItems()) {
                productService.replenishProductStock(item.productId(), item.quantity());
            }
            order.cancel();
            orderRepository.save(order);
        }
    }
}
