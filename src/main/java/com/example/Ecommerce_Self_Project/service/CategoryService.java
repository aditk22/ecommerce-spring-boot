package com.example.Ecommerce_Self_Project.service;

import com.example.Ecommerce_Self_Project.dto.request.CategoryRequest;
import com.example.Ecommerce_Self_Project.dto.response.CategoryResponse;
import com.example.Ecommerce_Self_Project.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.Ecommerce_Self_Project.repository.CategoryRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public CategoryResponse createCategory(CategoryRequest req) {
        if (categoryRepository.existsByNameIgnoreCase(req.getName())) {
            throw new IllegalArgumentException("Category with this name already exists");
        }
        Category c = Category.builder()
                .name(req.getName())
                .description(req.getDescription())
                .build();
        Category saved = categoryRepository.save(c);
        return toResponse(saved);
    }

    public List<CategoryResponse> listAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public CategoryResponse getById(Integer id) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
        return toResponse(c);
    }

    public void deleteById(Integer id) {
        if (!categoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .categoryId(c.getCategoryId())
                .name(c.getName())
                .description(c.getDescription())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}