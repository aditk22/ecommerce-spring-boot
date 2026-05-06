package com.example.Ecommerce_Self_Project.transformer;

import com.example.Ecommerce_Self_Project.dto.response.OrderItemResponse;
import com.example.Ecommerce_Self_Project.dto.response.OrderResponse;
import com.example.Ecommerce_Self_Project.model.Order;
import com.example.Ecommerce_Self_Project.model.OrderItem;

import java.util.List;
import java.util.stream.Collectors;

public final class OrderTransformer {

    private OrderTransformer() {}

    public static OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(OrderTransformer::itemToResponse)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .userId(order.getUser() != null ? order.getUser().getUserId() : null)
                .shippingAddress(order.getShippingAddress())
                .items(items)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    private static OrderItemResponse itemToResponse(OrderItem oi) {
        return OrderItemResponse.builder()
                .productId(oi.getProduct() != null ? oi.getProduct().getProductId() : null)
                .name(oi.getProduct() != null ? oi.getProduct().getName() : null)
                .quantity(oi.getQuantity())
                .unitPrice(oi.getUnitPrice())
                .lineTotal(oi.getLineTotal())
                .build();
    }
}
