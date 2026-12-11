package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.domain.ports.out.OrderEventPublisher;
import com.example.pedido_service.domain.ports.out.OrderRepository;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class BeanConfigurationTest {

    @Test
    void shouldCreateProductServiceBean() {
        BeanConfiguration config = new BeanConfiguration();
        ProductRepository mockRepository = mock(ProductRepository.class);

        ProductService productService = config.productService(mockRepository);

        assertNotNull(productService);
    }

    @Test
    void shouldCreateTransactionalOrderServiceBean() {
        BeanConfiguration config = new BeanConfiguration();
        OrderRepository orderRepository = mock(OrderRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        OrderEventPublisher orderEventPublisher = mock(OrderEventPublisher.class);

        OrderService orderService = config.orderService(orderRepository, productRepository, orderEventPublisher);

        assertNotNull(orderService);
        assertInstanceOf(TransactionalOrderService.class, orderService);
    }
}
