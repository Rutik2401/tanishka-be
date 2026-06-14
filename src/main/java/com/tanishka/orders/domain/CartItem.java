package com.tanishka.orders.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cart_id", nullable = false)
    private UUID cartId;

    @Column(name = "variant_id", nullable = false)
    private Long variantId;

    @Column(nullable = false)
    private int quantity;

    protected CartItem() {}

    public CartItem(UUID cartId, Long variantId, int quantity) {
        this.cartId = cartId;
        this.variantId = variantId;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public UUID getCartId() { return cartId; }
    public Long getVariantId() { return variantId; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void addQuantity(int delta) { this.quantity += delta; }
}
