package com.example.Ecommerce_Self_Project.repository;

import com.example.Ecommerce_Self_Project.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    // you may add custom methods if needed
}
