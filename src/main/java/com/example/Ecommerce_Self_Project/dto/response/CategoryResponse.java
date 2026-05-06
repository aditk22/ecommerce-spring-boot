package com.example.Ecommerce_Self_Project.dto.response;

import lombok.*;
import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoryResponse {
    private Integer categoryId;
    private String name;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;
}