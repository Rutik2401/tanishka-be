package com.tanishka.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A catalogue product. The SKU-level entity is {@link ProductVariant}.
 * {@code search_tsv} is maintained by a DB trigger and is not mapped here.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "product_code", nullable = false, unique = true)
    private String productCode;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_mr", nullable = false)
    private String nameMr;

    @Column(name = "description_en")
    private String descriptionEn;

    @Column(name = "description_mr")
    private String descriptionMr;

    private String gender;

    @Column(name = "base_price", nullable = false)
    private BigDecimal basePrice = BigDecimal.ZERO;

    @Column(name = "hsn_code")
    private String hsnCode;

    @Column(name = "gst_rate", nullable = false)
    private BigDecimal gstRate = new BigDecimal("5.00");

    @Column(name = "is_combo", nullable = false)
    private boolean combo = false;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "size_chart_id")
    private Long sizeChartId;

    protected Product() {}

    /** Factory for admin creation; fields are populated via setters. */
    public static Product create() {
        return new Product();
    }

    public Long getId() { return id; }
    public Long getCategoryId() { return categoryId; }
    public String getProductCode() { return productCode; }
    public String getSlug() { return slug; }
    public String getNameEn() { return nameEn; }
    public String getNameMr() { return nameMr; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getDescriptionMr() { return descriptionMr; }
    public String getGender() { return gender; }
    public BigDecimal getBasePrice() { return basePrice; }
    public String getHsnCode() { return hsnCode; }
    public BigDecimal getGstRate() { return gstRate; }
    public boolean isCombo() { return combo; }
    public boolean isActive() { return active; }
    public Long getSizeChartId() { return sizeChartId; }

    // --- mutation (admin) ---
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public void setSlug(String slug) { this.slug = slug; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public void setNameMr(String nameMr) { this.nameMr = nameMr; }
    public void setDescriptionEn(String v) { this.descriptionEn = v; }
    public void setDescriptionMr(String v) { this.descriptionMr = v; }
    public void setGender(String gender) { this.gender = gender; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }
    public void setGstRate(BigDecimal gstRate) { this.gstRate = gstRate; }
    public void setCombo(boolean combo) { this.combo = combo; }
    public void setActive(boolean active) { this.active = active; }
    public void setSizeChartId(Long sizeChartId) { this.sizeChartId = sizeChartId; }
}
