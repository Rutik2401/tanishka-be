package com.tanishka.orders.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @Column(name = "order_type", nullable = false)
    private String orderType;

    @Column(nullable = false)
    private String status = "PENDING";

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "school_id")
    private Long schoolId;

    @Column(name = "class_label")
    private String classLabel;

    @Column(name = "address_id")
    private Long addressId;

    @Column(name = "delivery_mode")
    private String deliveryMode;

    @Column(nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(name = "tax_total", nullable = false)
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Column(name = "grand_total", nullable = false)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "payment_status", nullable = false)
    private String paymentStatus = "UNPAID";

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "is_credit", nullable = false)
    private boolean credit = false;

    @Column(name = "placed_by")
    private UUID placedBy;

    private String notes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private java.time.OffsetDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {}

    public static Order create(String orderType, UUID customerId, UUID placedBy) {
        Order o = new Order();
        o.orderType = orderType;
        o.customerId = customerId;
        o.placedBy = placedBy;
        o.status = "PENDING";
        return o;
    }

    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public String getOrderType() { return orderType; }
    public String getStatus() { return status; }
    public UUID getCustomerId() { return customerId; }
    public Long getSchoolId() { return schoolId; }
    public String getClassLabel() { return classLabel; }
    public Long getAddressId() { return addressId; }
    public String getDeliveryMode() { return deliveryMode; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getTaxTotal() { return taxTotal; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getPaymentMethod() { return paymentMethod; }
    public boolean isCredit() { return credit; }
    public String getNotes() { return notes; }
    public java.time.OffsetDateTime getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }

    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public void setStatus(String status) { this.status = status; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setDelivery(Long addressId, String deliveryMode) {
        this.addressId = addressId;
        this.deliveryMode = deliveryMode;
    }
    public void setSchoolContext(Long schoolId, String classLabel) {
        this.schoolId = schoolId;
        this.classLabel = classLabel;
    }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCredit(boolean credit) { this.credit = credit; }

    public void addItem(OrderItem item) { this.items.add(item); }

    public void setTotals(BigDecimal subtotal, BigDecimal discount, BigDecimal taxTotal, BigDecimal grandTotal) {
        this.subtotal = subtotal;
        this.discount = discount;
        this.taxTotal = taxTotal;
        this.grandTotal = grandTotal;
    }
}
