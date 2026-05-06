package com.example.Ecommerce_Self_Project.dto.request;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AddToCartRequest {
    private Integer productId;
    private Integer quantity;
}