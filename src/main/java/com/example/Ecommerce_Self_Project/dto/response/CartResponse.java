package com.example.Ecommerce_Self_Project.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CartResponse {
    private Integer cartId;
    private List<CartItemResponse> items;
    private BigDecimal totalAmount;
}
