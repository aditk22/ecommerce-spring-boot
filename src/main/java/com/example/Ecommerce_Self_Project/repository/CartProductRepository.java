package com.example.Ecommerce_Self_Project.repository;

import com.example.Ecommerce_Self_Project.model.CartProduct;
import com.example.Ecommerce_Self_Project.model.CartProductId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartProductRepository extends JpaRepository<CartProduct, CartProductId> {
    List<CartProduct> findByCart_CartId(Integer cartId);
}
