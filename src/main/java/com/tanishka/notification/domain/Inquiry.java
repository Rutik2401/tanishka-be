package com.tanishka.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Lead capture: contact messages and "request to add my school". */
@Entity
@Table(name = "inquiries")
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private String message;

    /** CONTACT | SCHOOL_REQUEST */
    private String source;

    @Column(name = "school_name")
    private String schoolName;

    private String village;

    @Column(nullable = false)
    private String status = "NEW";

    protected Inquiry() {}

    public static Inquiry schoolRequest(String name, String phone, String schoolName, String village, String message) {
        Inquiry i = new Inquiry();
        i.name = name;
        i.phone = phone;
        i.schoolName = schoolName;
        i.village = village;
        i.message = message;
        i.source = "SCHOOL_REQUEST";
        i.status = "NEW";
        return i;
    }

    public Long getId() { return id; }
    public String getStatus() { return status; }
    public String getSource() { return source; }
}
