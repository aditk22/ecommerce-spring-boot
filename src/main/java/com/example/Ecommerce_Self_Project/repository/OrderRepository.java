package com.example.Ecommerce_Self_Project.repository;

import com.example.Ecommerce_Self_Project.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser_UserId(Integer userId);
}