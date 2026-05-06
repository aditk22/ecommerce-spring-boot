package com.example.Ecommerce_Self_Project.repository;

import com.example.Ecommerce_Self_Project.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // name search but only active products
    Page<Product> findByNameContainingIgnoreCaseAndActiveTrue(String q, Pageable pageable);

    // category search but only active products
    Page<Product> findByCategoryCategoryIdAndActiveTrue(Integer categoryId, Pageable pageable);

    // list only active products
    Page<Product> findByActiveTrue(Pageable pageable);

    // keep the old methods if other code relies on them (optional)
    Page<Product> findByNameContainingIgnoreCase(String q, Pageable pageable);
    Page<Product> findByCategoryCategoryId(Integer categoryId, Pageable pageable);
}
