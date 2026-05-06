package com.example.Ecommerce_Self_Project.transformer;

import com.example.Ecommerce_Self_Project.dto.request.UserRegisterRequest;
import com.example.Ecommerce_Self_Project.dto.response.UserResponse;
import com.example.Ecommerce_Self_Project.model.User;

public class UserTransformer {

    public static User fromRegisterRequest(UserRegisterRequest req, String hashedPassword) {
        return User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(hashedPassword)
                .build();
    }

    public static UserResponse toResponse(User u) {
        return UserResponse.builder()
                .userId(u.getUserId())
                .name(u.getName())
                .email(u.getEmail())
                .build();
    }
}
