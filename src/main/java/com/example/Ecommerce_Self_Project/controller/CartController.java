package com.example.Ecommerce_Self_Project.controller;

import com.example.Ecommerce_Self_Project.dto.request.AddToCartRequest;
import com.example.Ecommerce_Self_Project.dto.response.CartResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.Ecommerce_Self_Project.service.CartService;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/{userId}/add")
    public ResponseEntity<CartResponse> addToCart(
            @PathVariable Integer userId,
            @RequestBody AddToCartRequest req) {
        return ResponseEntity.ok(cartService.addToCart(userId, req));
    }

    @DeleteMapping("/{userId}/remove/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @PathVariable Integer userId,
            @PathVariable Integer productId) {
        return ResponseEntity.ok(cartService.removeItem(userId, productId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable Integer userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<CartResponse> clearCart(@PathVariable Integer userId) {
        return ResponseEntity.ok(cartService.clearCart(userId));
    }
}