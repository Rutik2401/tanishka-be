package com.tanishka.inventory.domain;

import java.io.Serializable;
import java.util.Objects;

/** Composite key for {@link StockBalance}: (variant, warehouse). */
public class StockBalanceId implements Serializable {

    private Long variantId;
    private Long warehouseId;

    public StockBalanceId() {}

    public StockBalanceId(Long variantId, Long warehouseId) {
        this.variantId = variantId;
        this.warehouseId = warehouseId;
    }

    public Long getVariantId() { return variantId; }
    public Long getWarehouseId() { return warehouseId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StockBalanceId that)) return false;
        return Objects.equals(variantId, that.variantId) && Objects.equals(warehouseId, that.warehouseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(variantId, warehouseId);
    }
}
