package com.example.Ecommerce_Self_Project.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoryRequest {
    @NotBlank
    private String name;

    private String description;
}