package com.example.pedido_service.infrastructure.adapters.in.rest;

import com.example.pedido_service.domain.exceptions.ProductNotFoundException;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.CreateProductCommand;
import com.example.pedido_service.domain.ports.in.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProductController(productService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void shouldCreateProductSuccessfullyReturning201AndLocationAndJson() throws Exception {
        UUID productId = UUID.randomUUID();
        Product product = new Product(productId, "Mechanical Keyboard", "RGB Backlit", 25, new BigDecimal("149.99"));

        when(productService.createProduct(any(CreateProductCommand.class))).thenReturn(productId);
        when(productService.getProduct(productId)).thenReturn(product);

        String json = """
                {
                    "name": "Mechanical Keyboard",
                    "description": "RGB Backlit",
                    "amount": 25,
                    "price": 149.99
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/products/" + productId)))
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.name").value("Mechanical Keyboard"))
                .andExpect(jsonPath("$.description").value("RGB Backlit"))
                .andExpect(jsonPath("$.amount").value(25))
                .andExpect(jsonPath("$.price").value(149.99));
    }

    @Test
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        String json = """
                {
                    "name": "   ",
                    "description": "RGB Backlit",
                    "amount": 25,
                    "price": 149.99
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Request Content"))
                .andExpect(jsonPath("$.errors.name").value("Product name cannot be null or blank"));
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsNegative() throws Exception {
        String json = """
                {
                    "name": "Monitor",
                    "amount": -5,
                    "price": 300.00
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("Stock amount must be greater than or equal to 0"));
    }

    @Test
    void shouldReturnBadRequestWhenPriceIsZeroOrNull() throws Exception {
        String jsonZeroPrice = """
                {
                    "name": "Mouse",
                    "amount": 10,
                    "price": 0
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonZeroPrice))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").value("Price must be greater than 0"));
    }

    @Test
    void shouldGetProductResponseByIdSuccessfully() throws Exception {
        UUID productId = UUID.randomUUID();
        Product product = new Product(productId, "Webcam", "1080p HD", 15, new BigDecimal("89.90"));
        when(productService.getProduct(productId)).thenReturn(product);

        mockMvc.perform(get("/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.name").value("Webcam"))
                .andExpect(jsonPath("$.description").value("1080p HD"))
                .andExpect(jsonPath("$.amount").value(15))
                .andExpect(jsonPath("$.price").value(89.90));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        UUID productId = UUID.randomUUID();
        when(productService.getProduct(productId)).thenThrow(new ProductNotFoundException(productId));

        mockMvc.perform(get("/products/" + productId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Product Not Found"));
    }
}
