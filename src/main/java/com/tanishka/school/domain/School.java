package com.tanishka.school.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "schools")
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "udise_code")
    private String udiseCode;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_mr", nullable = false)
    private String nameMr;

    @Column(name = "school_type", nullable = false)
    private String schoolType;

    @Column(name = "village_id", nullable = false)
    private Long villageId;

    private String address;

    @Column(name = "contact_name")
    private String contactName;

    @Column(name = "contact_phone")
    private String contactPhone;

    private String gstin;

    /** Class labels offered, e.g. {"1","2",...}. Maps to PostgreSQL text[]. */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "classes", columnDefinition = "text[]")
    private List<String> classes;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected School() {}

    public Long getId() { return id; }
    public String getUdiseCode() { return udiseCode; }
    public String getNameEn() { return nameEn; }
    public String getNameMr() { return nameMr; }
    public String getSchoolType() { return schoolType; }
    public Long getVillageId() { return villageId; }
    public String getAddress() { return address; }
    public String getContactName() { return contactName; }
    public String getContactPhone() { return contactPhone; }
    public String getGstin() { return gstin; }
    public List<String> getClasses() { return classes == null ? List.of() : classes; }
    public boolean isActive() { return active; }
}
