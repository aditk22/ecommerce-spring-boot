package com.example.Ecommerce_Self_Project.transformer;

import com.example.Ecommerce_Self_Project.dto.response.CartItemResponse;
import com.example.Ecommerce_Self_Project.dto.response.CartResponse;
import com.example.Ecommerce_Self_Project.model.Cart;
import com.example.Ecommerce_Self_Project.model.CartProduct;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CartTransformer {

    public static CartResponse toResponse(Cart cart) {
        if (cart == null) {
            return CartResponse.builder()
                    .cartId(null)
                    .items(java.util.Collections.emptyList())
                    .totalAmount(BigDecimal.ZERO)
                    .build();
        }
        List<CartItemResponse> items = cart.getItems().stream()
                .map(CartTransformer::toItemResponse)
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(i -> i.getLineTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .cartId(cart.getCartId())
                .items(items)
                .totalAmount(total)
                .build();
    }

    public static CartItemResponse toItemResponse(CartProduct cp) {
        return CartItemResponse.builder()
                .productId(cp.getProduct().getProductId())
                .productName(cp.getProduct().getName())
                .quantity(cp.getQuantity())
                .unitPrice(cp.getProduct().getPrice())
                .lineTotal(cp.getProduct().getPrice().multiply(java.math.BigDecimal.valueOf(cp.getQuantity())))
                .build();
    }
}
