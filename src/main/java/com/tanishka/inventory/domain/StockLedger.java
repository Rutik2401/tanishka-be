package com.tanishka.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/** Immutable stock movement record — the source of truth for inventory. */
@Entity
@Table(name = "stock_ledger")
public class StockLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "variant_id", nullable = false)
    private Long variantId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "movement_type", nullable = false)
    private String movementType;

    @Column(nullable = false)
    private int qty;

    @Column(name = "balance_after", nullable = false)
    private int balanceAfter;

    @Column(name = "ref_type")
    private String refType;

    @Column(name = "ref_id")
    private Long refId;

    private String reason;

    @Column(name = "created_by")
    private UUID createdBy;

    protected StockLedger() {}

    public StockLedger(Long variantId, Long warehouseId, String movementType, int qty,
                       int balanceAfter, String refType, Long refId, UUID createdBy) {
        this.variantId = variantId;
        this.warehouseId = warehouseId;
        this.movementType = movementType;
        this.qty = qty;
        this.balanceAfter = balanceAfter;
        this.refType = refType;
        this.refId = refId;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
}
