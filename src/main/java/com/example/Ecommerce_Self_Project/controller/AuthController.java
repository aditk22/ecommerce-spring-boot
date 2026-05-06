package com.example.Ecommerce_Self_Project.controller;

import com.example.Ecommerce_Self_Project.dto.request.AuthRequest;
import com.example.Ecommerce_Self_Project.dto.request.UserRegisterRequest;
import com.example.Ecommerce_Self_Project.dto.response.AuthResponse;
import jakarta.validation.Valid;
import com.example.Ecommerce_Self_Project.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.Ecommerce_Self_Project.security.JwtUtils;
import com.example.Ecommerce_Self_Project.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterRequest req) {
        User created = userService.register(req);
        return ResponseEntity.ok(created.getEmail());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtUtils.generateToken(request.getEmail());
        AuthResponse resp = AuthResponse.builder().token(token).build();
        return ResponseEntity.ok(resp);
    }
}