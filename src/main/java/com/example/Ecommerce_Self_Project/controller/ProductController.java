package com.example.Ecommerce_Self_Project.controller;

import com.example.Ecommerce_Self_Project.dto.request.ProductRequest;
import com.example.Ecommerce_Self_Project.dto.response.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.Ecommerce_Self_Project.service.ProductService;

import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // Create product
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest req) {
        ProductResponse resp = productService.createProduct(req);
        return ResponseEntity.ok(resp);
    }

    // Get by id
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable("id") Integer id) {
        ProductResponse resp = productService.getProductById(id);
        return ResponseEntity.ok(resp);
    }

    // List with optional search & category, and pagination
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> listProducts(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        Page<ProductResponse> results = productService.listProducts(Optional.ofNullable(q), Optional.ofNullable(categoryId), page, size);
        return ResponseEntity.ok(results);
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable("id") Integer id,
                                                         @Valid @RequestBody ProductRequest req) {
        ProductResponse resp = productService.updateProduct(id, req);
        return ResponseEntity.ok(resp);
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable("id") Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}