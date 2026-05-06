package com.example.Ecommerce_Self_Project.transformer;

import com.example.Ecommerce_Self_Project.dto.request.ProductRequest;
import com.example.Ecommerce_Self_Project.dto.response.ProductResponse;
import com.example.Ecommerce_Self_Project.model.Product;

public class ProductTransformer {

    public static Product toEntity(ProductRequest req) {
        return Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .stockQuantity(req.getStockQuantity())
                .build();
    }

    public static ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .productId(p.getProductId())
                .name(p.getName())
                .description(p.getDescription())
                .price(p.getPrice())
                .stockQuantity(p.getStockQuantity())
                .categoryId(p.getCategory() != null ? p.getCategory().getCategoryId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .build();
    }
}
