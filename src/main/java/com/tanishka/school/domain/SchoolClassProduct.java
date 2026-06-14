package com.tanishka.school.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Approved catalogue mapping: which product is approved for a school + class.
 * The catalog module (Phase 1) owns Product; here we only hold the mapping and
 * expose product IDs for the drill-down.
 */
@Entity
@Table(name = "school_class_products")
public class SchoolClassProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "class_label", nullable = false)
    private String classLabel;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "is_mandatory", nullable = false)
    private boolean mandatory = true;

    protected SchoolClassProduct() {}

    public Long getId() { return id; }
    public Long getSchoolId() { return schoolId; }
    public String getClassLabel() { return classLabel; }
    public Long getProductId() { return productId; }
    public boolean isMandatory() { return mandatory; }
}
