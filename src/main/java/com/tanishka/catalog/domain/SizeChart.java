package com.tanishka.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Size chart with measurement data stored as JSONB (kept as a raw JSON string). */
@Entity
@Table(name = "size_charts")
public class SizeChart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name_en")
    private String nameEn;

    @Column(name = "name_mr")
    private String nameMr;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String data;

    protected SizeChart() {}

    public Long getId() { return id; }
    public String getNameEn() { return nameEn; }
    public String getNameMr() { return nameMr; }
    public String getData() { return data; }
}
