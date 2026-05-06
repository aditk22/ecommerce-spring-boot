package com.example.Ecommerce_Self_Project.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserResponse {
    private Integer userId;
    private String name;
    private String email;
}

