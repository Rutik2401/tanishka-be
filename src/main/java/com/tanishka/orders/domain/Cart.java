package com.tanishka.orders.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "guest_token")
    private String guestToken;

    @Column(name = "school_id")
    private Long schoolId;

    @Column(name = "class_label")
    private String classLabel;

    protected Cart() {}

    public static Cart forUser(UUID userId) {
        Cart c = new Cart();
        c.id = UUID.randomUUID();
        c.userId = userId;
        return c;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public Long getSchoolId() { return schoolId; }
    public String getClassLabel() { return classLabel; }

    public void setSchoolContext(Long schoolId, String classLabel) {
        this.schoolId = schoolId;
        this.classLabel = classLabel;
    }
}
