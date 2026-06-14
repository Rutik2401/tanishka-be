package com.tanishka.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_images")
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private String url;

    @Column(name = "alt_en")
    private String altEn;

    @Column(name = "alt_mr")
    private String altMr;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "is_primary", nullable = false)
    private boolean primary = false;

    protected ProductImage() {}

    public ProductImage(Long productId, String url, String altEn, String altMr, int sortOrder, boolean primary) {
        this.productId = productId;
        this.url = url;
        this.altEn = altEn;
        this.altMr = altMr;
        this.sortOrder = sortOrder;
        this.primary = primary;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getUrl() { return url; }
    public String getAltEn() { return altEn; }
    public String getAltMr() { return altMr; }
    public int getSortOrder() { return sortOrder; }
    public boolean isPrimary() { return primary; }
}
