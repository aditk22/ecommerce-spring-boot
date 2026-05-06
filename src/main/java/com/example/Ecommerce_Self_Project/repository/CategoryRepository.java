package com.example.Ecommerce_Self_Project.repository;

import com.example.Ecommerce_Self_Project.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    boolean existsByNameIgnoreCase(String name);
}
