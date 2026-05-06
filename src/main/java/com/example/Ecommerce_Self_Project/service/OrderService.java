package com.example.Ecommerce_Self_Project.service;

import com.example.Ecommerce_Self_Project.dto.request.OrderRequest;
import com.example.Ecommerce_Self_Project.dto.response.OrderResponse;
import com.example.Ecommerce_Self_Project.enums.OrderStatus;
import com.example.Ecommerce_Self_Project.model.*;
import com.example.Ecommerce_Self_Project.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.Ecommerce_Self_Project.transformer.OrderTransformer;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired private UserRepository userRepository;
    @Autowired private CartRepository cartRepository;
    @Autowired private CartProductRepository cartProductRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderItemRepository orderItemRepository;
    @Autowired private EmailService emailService;

    /**
     * Place an order from the user's cart.
     * Business logic only. Mapping is delegated to OrderTransformer.
     */
    @Transactional
    public OrderResponse placeOrder(Integer userId, OrderRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user id"));

        Cart cart = user.getCart();
        if (cart == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        // create order entity (no DTOs here)
        Order order = Order.builder()
                .user(user)
                .shippingAddress(req.getShippingAddress())
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        order = orderRepository.save(order); // persist to obtain orderId

        BigDecimal total = BigDecimal.ZERO;

        // copy cart items into order items and decrement stock
        for (CartProduct cp : cart.getItems()) {
            Product prod = productRepository.findById(cp.getProduct().getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + cp.getProduct().getProductId()));

            if (prod.getStockQuantity() < cp.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + prod.getName());
            }

            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .product(prod)
                    .quantity(cp.getQuantity())
                    .unitPrice(prod.getPrice())
                    .lineTotal(prod.getPrice().multiply(BigDecimal.valueOf(cp.getQuantity())))
                    .build();

            oi = orderItemRepository.save(oi);
            order.getItems().add(oi);

            // decrement stock
            prod.setStockQuantity(prod.getStockQuantity() - cp.getQuantity());
            productRepository.save(prod);

            total = total.add(oi.getLineTotal());
        }

        // finalize order
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.CONFIRMED);
        order = orderRepository.save(order);

        // clear cart
        cartProductRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);

        // send confirmation email (best-effort; failures don't rollback order)
        emailService.sendOrderConfirmationEmail(user, order);

        // delegate mapping to transformer
        return OrderTransformer.toResponse(order);
    }

    public List<OrderResponse> getOrdersForUser(Integer userId) {
        List<Order> orders = orderRepository.findByUser_UserId(userId);
        return orders.stream().map(OrderTransformer::toResponse).collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        return OrderTransformer.toResponse(order);
    }
}