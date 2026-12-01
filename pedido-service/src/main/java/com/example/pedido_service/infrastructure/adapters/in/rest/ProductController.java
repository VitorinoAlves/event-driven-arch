package com.example.pedido_service.infrastructure.adapters.in.rest;

import com.example.pedido_service.domain.ports.in.CreateProductCommand;
import com.example.pedido_service.infrastructure.adapters.in.dtos.CreateProductRequest;
import com.example.pedido_service.domain.model.Product;
import com.example.pedido_service.domain.ports.in.ProductService;
import com.example.pedido_service.infrastructure.adapters.in.dtos.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request){
        UUID productId = productService.createProduct(new CreateProductCommand(request.name(), request.description(), request.amount(), request.price()));
        Product product = productService.getProduct(productId);

        ProductResponse response = new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getAmount(),
                product.getPrice()
        );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(productId)
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable UUID id) {
        Product product = productService.getProduct(id);
        ProductResponse productResponse = new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getAmount(), product.getPrice());
        return ResponseEntity.ok(productResponse);
    }
}
