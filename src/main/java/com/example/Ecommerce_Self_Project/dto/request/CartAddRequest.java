package com.example.Ecommerce_Self_Project.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CartAddRequest {
    @NotNull
    private Integer productId;

    @NotNull @Min(1)
    private Integer quantity;
}
