package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.application.OrderServiceImpl;
import com.example.pedido_service.application.ProductServiceImpl;
import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.domain.ports.out.OrderEventPublisher;
import com.example.pedido_service.domain.ports.out.OrderRepository;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public ProductService productService(ProductRepository productRepository) {
        return new ProductServiceImpl(productRepository);
    }

    @Bean
    public OrderService orderService(OrderRepository orderRepository, ProductRepository productRepository, OrderEventPublisher orderEventPublisher) {
        return new TransactionalOrderService(
                new OrderServiceImpl(orderRepository, productRepository, orderEventPublisher)
        );
    }
}
