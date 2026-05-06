package com.example.Ecommerce_Self_Project.service;

import com.example.Ecommerce_Self_Project.dto.request.ProductRequest;
import com.example.Ecommerce_Self_Project.dto.response.ProductResponse;
import com.example.Ecommerce_Self_Project.model.Category;
import com.example.Ecommerce_Self_Project.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import com.example.Ecommerce_Self_Project.repository.CategoryRepository;
import com.example.Ecommerce_Self_Project.repository.ProductRepository;
import com.example.Ecommerce_Self_Project.transformer.ProductTransformer;

import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public ProductResponse createProduct(ProductRequest req) {
        // ensure category exists
        Category cat = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid category id: " + req.getCategoryId()));

        Product p = ProductTransformer.toEntity(req);
        p.setCategory(cat);
        // active defaults to true via entity
        Product saved = productRepository.save(p);
        return ProductTransformer.toResponse(saved);
    }

    public ProductResponse getProductById(Integer id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
        return ProductTransformer.toResponse(p);
    }

    public Page<ProductResponse> listProducts(Optional<String> qOpt, Optional<Integer> categoryIdOpt, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by("createdAt").descending());
        Page<Product> pageEntity;

        if (qOpt.isPresent() && categoryIdOpt.isPresent()) {
            // search by name among active products, then filter by category in-memory
            pageEntity = productRepository.findByNameContainingIgnoreCaseAndActiveTrue(qOpt.get(), pageable);

            pageEntity = new PageImpl<>(
                    pageEntity.stream()
                            .filter(p -> p.getCategory() != null && p.getCategory().getCategoryId().equals(categoryIdOpt.get()))
                            .toList(),
                    pageable,
                    pageEntity.getTotalElements()
            );
        } else if (qOpt.isPresent()) {
            pageEntity = productRepository.findByNameContainingIgnoreCaseAndActiveTrue(qOpt.get(), pageable);
        } else if (categoryIdOpt.isPresent()) {
            pageEntity = productRepository.findByCategoryCategoryIdAndActiveTrue(categoryIdOpt.get(), pageable);
        } else {
            pageEntity = productRepository.findByActiveTrue(pageable);
        }

        return pageEntity.map(ProductTransformer::toResponse);
    }

    public ProductResponse updateProduct(Integer id, ProductRequest req) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        // update fields
        existing.setName(req.getName());
        existing.setDescription(req.getDescription());
        existing.setPrice(req.getPrice());
        existing.setStockQuantity(req.getStockQuantity());

        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid category id: " + req.getCategoryId()));
            existing.setCategory(cat);
        }

        Product saved = productRepository.save(existing);
        return ProductTransformer.toResponse(saved);
    }

    public void deleteProduct(Integer id) {
        // soft-delete: mark inactive instead of physical delete
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        // if already inactive, treat as not found or no-op (we do no-op)
        if (!existing.isActive()) {
            return;
        }

        existing.setActive(false);
        productRepository.save(existing);
    }
}
