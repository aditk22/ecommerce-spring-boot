package com.example.Ecommerce_Self_Project.controller;

import com.example.Ecommerce_Self_Project.dto.request.OrderRequest;
import com.example.Ecommerce_Self_Project.dto.response.OrderResponse;
import com.example.Ecommerce_Self_Project.model.User;
import com.example.Ecommerce_Self_Project.service.OrderService;
import com.example.Ecommerce_Self_Project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    // Place order from cart — now protected: checks token subject -> user -> id matches path
    @PostMapping("/place/{userId}")
    public ResponseEntity<OrderResponse> placeOrder(
            @PathVariable Integer userId,
            @Valid @RequestBody OrderRequest req,
            Authentication auth) {

        // 1) must be authenticated
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        // 2) token subject (auth.getName()) should be the user's email (as your tokens store email in 'sub')
        String tokenSubject = auth.getName();
        if (tokenSubject == null || tokenSubject.isBlank()) {
            return ResponseEntity.status(401).build();
        }

        // 3) find user by email in DB
        User tokenUser = userService.findByEmail(tokenSubject);
        if (tokenUser == null) {
            return ResponseEntity.status(401).build();
        }

        // 4) compare DB user id with the path userId
        // Adjust getter if your User entity uses a different method (getUserId() vs getId())
        Integer tokenUserId;
        try {
            tokenUserId = tokenUser.getUserId(); // common in your schema; change to getId() if needed
        } catch (Exception e) {
            // fallback: try a different getter name
            try {
                tokenUserId = (Integer) tokenUser.getClass().getMethod("getId").invoke(tokenUser);
            } catch (Exception ex) {
                return ResponseEntity.status(500).build(); // unexpected - cannot read id
            }
        }

        if (!Objects.equals(tokenUserId, userId)) {
            return ResponseEntity.status(401).body(null);
        }

        // 5) proceed with existing order creation logic using the verified userId
        OrderResponse resp = orderService.placeOrder(userId, req);
        return ResponseEntity.ok(resp);
    }

    // Get orders for user (left as-is)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersForUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(orderService.getOrdersForUser(userId));
    }

    // Get single order (left as-is)
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }
}
