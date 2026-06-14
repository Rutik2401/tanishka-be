package com.tanishka.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(unique = true)
    private String mobile;

    @Column(unique = true)
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(nullable = false)
    private String locale = "mr";

    @Column(name = "user_type", nullable = false)
    private String userType;

    @Column(name = "school_id")
    private Long schoolId;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "last_login_at")
    private OffsetDateTime lastLoginAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    protected User() {}

    public static User newCustomer(String fullName, String mobile, String locale) {
        User u = new User();
        u.id = UUID.randomUUID();
        u.fullName = fullName;
        u.mobile = mobile;
        u.locale = locale == null ? "mr" : locale;
        u.userType = "CUSTOMER";
        u.active = true;
        return u;
    }

    public static User newStaff(String fullName, String email, String passwordHash) {
        User u = new User();
        u.id = UUID.randomUUID();
        u.fullName = fullName;
        u.email = email;
        u.passwordHash = passwordHash;
        u.locale = "mr";
        u.userType = "STAFF";
        u.active = true;
        return u;
    }

    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public String getMobile() { return mobile; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getLocale() { return locale; }
    public String getUserType() { return userType; }
    public Long getSchoolId() { return schoolId; }
    public boolean isActive() { return active; }
    public OffsetDateTime getLastLoginAt() { return lastLoginAt; }
    public Set<Role> getRoles() { return roles; }

    public void setLocale(String locale) { this.locale = locale; }
    public void setLastLoginAt(OffsetDateTime ts) { this.lastLoginAt = ts; }
    public void addRole(Role role) { this.roles.add(role); }
}
