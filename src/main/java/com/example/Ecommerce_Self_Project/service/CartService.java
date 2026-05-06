package com.example.Ecommerce_Self_Project.service;

import com.example.Ecommerce_Self_Project.dto.request.AddToCartRequest;
import com.example.Ecommerce_Self_Project.dto.response.CartResponse;
import com.example.Ecommerce_Self_Project.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.Ecommerce_Self_Project.repository.CartProductRepository;
import com.example.Ecommerce_Self_Project.repository.CartRepository;
import com.example.Ecommerce_Self_Project.repository.ProductRepository;
import com.example.Ecommerce_Self_Project.repository.UserRepository;
import com.example.Ecommerce_Self_Project.transformer.CartTransformer;

@Service
public class CartService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CartProductRepository cartProductRepository;

    public CartResponse addToCart(Integer userId, AddToCartRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        Cart cart = user.getCart();
        if (cart == null) {
            cart = Cart.builder().build();
            user.setCart(cart);
            user = userRepository.save(user); // ensure cart persisted and id generated
            cart = user.getCart();
        }

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid product id"));

        if (req.getQuantity() == null || req.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        var cpId = new CartProductId(cart.getCartId(), product.getProductId());
        CartProduct cartProduct = cartProductRepository.findById(cpId).orElse(null);

        if (cartProduct == null) {
            cartProduct = new CartProduct();
            cartProduct.setId(cpId);
            cartProduct.setCart(cart);
            cartProduct.setProduct(product);
            cartProduct.setQuantity(req.getQuantity());
        } else {
            cartProduct.setQuantity(req.getQuantity());
        }

        cartProductRepository.save(cartProduct);
        cart = cartRepository.findById(cart.getCartId()).orElse(cart);

        return CartTransformer.toResponse(cart);
    }

    public CartResponse removeItem(Integer userId, Integer productId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        Cart cart = user.getCart();
        if (cart == null) throw new IllegalArgumentException("Cart is empty");

        var cpId = new CartProductId(cart.getCartId(), productId);
        if (!cartProductRepository.existsById(cpId)) {
            throw new IllegalArgumentException("This product is not in the cart");
        }

        cartProductRepository.deleteById(cpId);
        cart = cartRepository.findById(cart.getCartId()).orElse(cart);

        return CartTransformer.toResponse(cart);
    }

    public CartResponse getCart(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        Cart cart = user.getCart();
        if (cart == null) return CartTransformer.toResponse(null);

        cart = cartRepository.findById(cart.getCartId()).orElse(cart);
        return CartTransformer.toResponse(cart);
    }

    public CartResponse clearCart(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        Cart cart = user.getCart();
        if (cart == null) return CartTransformer.toResponse(null);

        cartProductRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);

        return CartTransformer.toResponse(cart);
    }
}