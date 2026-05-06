package com.example.Ecommerce_Self_Project.repository;

import com.example.Ecommerce_Self_Project.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}