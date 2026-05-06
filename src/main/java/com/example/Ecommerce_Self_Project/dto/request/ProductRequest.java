package com.example.Ecommerce_Self_Project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProductRequest {
    @NotBlank
    private String name;

    private String description;

    @NotNull
    private Integer categoryId;

    @NotNull @PositiveOrZero
    private BigDecimal price;

    @NotNull @PositiveOrZero
    private Integer stockQuantity;
}
