package com.example.Ecommerce_Self_Project.service;

import com.example.Ecommerce_Self_Project.dto.request.UserRegisterRequest;
import com.example.Ecommerce_Self_Project.model.Cart;
import com.example.Ecommerce_Self_Project.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.Ecommerce_Self_Project.repository.UserRepository;
import com.example.Ecommerce_Self_Project.transformer.UserTransformer;

import java.util.Collections;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ Constructor injection removes circular dependency
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(UserRegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        String hashed = passwordEncoder.encode(req.getPassword());
        User u = UserTransformer.fromRegisterRequest(req, hashed);

        // create an empty cart and assign (so user always has a cart)
        Cart cart = Cart.builder().build();
        u.setCart(cart);

        return userRepository.save(u);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPassword())
                .authorities(Collections.emptyList()) // no roles yet
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    // helper to fetch user entity by email
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
}
