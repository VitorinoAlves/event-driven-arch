package com.example.pedido_service.infrastructure.configuration;

import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.Test;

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
}
