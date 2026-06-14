package com.tanishka.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** The SKU: a sellable size/color of a product. */
@Entity
@Table(name = "product_variants")
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String size;

    private String color;

    private String barcode;

    /** Overrides product.base_price when set. */
    private BigDecimal price;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "backorder_enabled", nullable = false)
    private boolean backorderEnabled = false;

    protected ProductVariant() {}

    public ProductVariant(Long productId, String sku, String size, String color, BigDecimal price) {
        this.productId = productId;
        this.sku = sku;
        this.size = size;
        this.color = color;
        this.price = price;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getSku() { return sku; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public String getBarcode() { return barcode; }
    public BigDecimal getPrice() { return price; }
    public boolean isActive() { return active; }
    public boolean isBackorderEnabled() { return backorderEnabled; }

    public void setPrice(BigDecimal price) { this.price = price; }
    public void setActive(boolean active) { this.active = active; }
    public void setColor(String color) { this.color = color; }
}
