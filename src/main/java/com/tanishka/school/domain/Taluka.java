package com.tanishka.school.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "talukas")
public class Taluka {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "district_id", nullable = false)
    private Long districtId;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_mr", nullable = false)
    private String nameMr;

    protected Taluka() {}

    public Long getId() { return id; }
    public Long getDistrictId() { return districtId; }
    public String getNameEn() { return nameEn; }
    public String getNameMr() { return nameMr; }
}
