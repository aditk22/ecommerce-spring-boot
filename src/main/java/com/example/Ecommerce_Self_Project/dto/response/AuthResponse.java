package com.example.Ecommerce_Self_Project.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
}
