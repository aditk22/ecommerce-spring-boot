package com.example.Ecommerce_Self_Project.service;

import com.example.Ecommerce_Self_Project.model.Order;
import com.example.Ecommerce_Self_Project.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Simple notification service — wraps JavaMailSender.
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // Call this after an order is successfully placed
    public void sendOrderConfirmationEmail(User user, Order order) {
        if (user == null || user.getEmail() == null) return;

        String subject = "Order Confirmed — Order #" + order.getOrderId();
        StringBuilder sb = new StringBuilder();
        sb.append("Hi ").append(user.getName()).append(",\n\n");
        sb.append("Thank you for your order. Your order has been received and confirmed.\n\n");
        sb.append("Order details:\n");
        sb.append("Order ID: ").append(order.getOrderId()).append("\n");
        sb.append("Total: ₹").append(order.getTotalAmount()).append("\n");
        sb.append("Shipping address: ").append(order.getShippingAddress()).append("\n\n");
        sb.append("Items:\n");
        order.getItems().forEach(oi -> {
            sb.append("- ").append(oi.getProduct() != null ? oi.getProduct().getName() : "Unknown")
                    .append(" x").append(oi.getQuantity())
                    .append(" @ ").append(oi.getUnitPrice())
                    .append(" = ").append(oi.getLineTotal())
                    .append("\n");
        });
        sb.append("\nWe will notify you when your order ships.\n\n");
        sb.append("Best regards,\nEcommerce Team");

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(user.getEmail());
        msg.setSubject(subject);
        msg.setText(sb.toString());
        // Optionally setFrom if required: msg.setFrom("no-reply@yourdomain.com");

        try {
            mailSender.send(msg);
        } catch (Exception ex) {
            // For now, do not fail order if email sending fails; just log (or add logging)
            System.err.println("Failed to send email: " + ex.getMessage());
        }
    }
}

