package com.example.Ecommerce_Self_Project.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "cart_product")
public class CartProduct {
    @EmbeddedId
    private CartProductId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("cartId")
    @JoinColumn(name = "cart_id")
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId")
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @CreationTimestamp
    private Instant addedAt;

    @UpdateTimestamp
    private Instant updatedAt;

    // convenience constructor for easier creation
    public static CartProduct of(Cart cart, Product product, int quantity) {
        CartProduct cp = new CartProduct();
        cp.setId(new CartProductId(cart.getCartId(), product.getProductId()));
        cp.setCart(cart);
        cp.setProduct(product);
        cp.setQuantity(quantity);
        return cp;
    }
}
