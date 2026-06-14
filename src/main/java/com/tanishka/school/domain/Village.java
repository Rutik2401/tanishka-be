package com.tanishka.school.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "villages")
public class Village {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "taluka_id", nullable = false)
    private Long talukaId;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_mr", nullable = false)
    private String nameMr;

    private String pincode;

    protected Village() {}

    public Long getId() { return id; }
    public Long getTalukaId() { return talukaId; }
    public String getNameEn() { return nameEn; }
    public String getNameMr() { return nameMr; }
    public String getPincode() { return pincode; }
}
