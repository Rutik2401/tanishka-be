package com.tanishka.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Fast-read stock projection per (variant, warehouse). Optimistically locked. */
@Entity
@Table(name = "stock_balance")
@IdClass(StockBalanceId.class)
public class StockBalance {

    @Id
    @Column(name = "variant_id")
    private Long variantId;

    @Id
    @Column(name = "warehouse_id")
    private Long warehouseId;

    @Column(name = "on_hand_qty", nullable = false)
    private int onHandQty = 0;

    @Column(name = "reserved_qty", nullable = false)
    private int reservedQty = 0;

    @Column(name = "damaged_qty", nullable = false)
    private int damagedQty = 0;

    @Column(name = "reorder_level", nullable = false)
    private int reorderLevel = 0;

    @Column(name = "reorder_qty", nullable = false)
    private int reorderQty = 0;

    @Version
    @Column(nullable = false)
    private int version;

    protected StockBalance() {}

    public StockBalance(Long variantId, Long warehouseId) {
        this.variantId = variantId;
        this.warehouseId = warehouseId;
    }

    public Long getVariantId() { return variantId; }
    public Long getWarehouseId() { return warehouseId; }
    public int getOnHandQty() { return onHandQty; }
    public int getReservedQty() { return reservedQty; }
    public int getReorderLevel() { return reorderLevel; }

    public int available() {
        return onHandQty - reservedQty;
    }

    public void addOnHand(int qty) { this.onHandQty += qty; }
    public void reserve(int qty) { this.reservedQty += qty; }
    public void release(int qty) { this.reservedQty = Math.max(0, this.reservedQty - qty); }

    /** Issue stock out for a previously-reserved quantity (ship). */
    public void issueReserved(int qty) {
        this.reservedQty = Math.max(0, this.reservedQty - qty);
        this.onHandQty = Math.max(0, this.onHandQty - qty);
    }
}
