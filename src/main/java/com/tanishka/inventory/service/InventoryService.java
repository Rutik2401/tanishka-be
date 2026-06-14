package com.tanishka.inventory.service;

import java.util.List;
import java.util.Map;

/**
 * Public stock contract for other modules (orders). All write methods are
 * ledger-first: they append an immutable {@code stock_ledger} row and update
 * the {@code stock_balance} projection in the caller's transaction.
 */
public interface InventoryService {

    /** Resolve the default (MAIN) warehouse id. */
    Long defaultWarehouseId();

    /** Available (on_hand − reserved) per variant at the given warehouse. */
    Map<Long, Integer> availability(List<Long> variantIds, Long warehouseId);

    /** Reserve stock for a confirmed order (ALLOCATE). Throws OUT_OF_STOCK if short. */
    void reserve(Long variantId, Long warehouseId, int qty, String refType, Long refId);

    /** Release a prior reservation (DEALLOCATE) — e.g. on cancel. */
    void release(Long variantId, Long warehouseId, int qty, String refType, Long refId);

    /** Issue reserved stock out of the warehouse (STOCK_OUT) — e.g. on ship. */
    void issue(Long variantId, Long warehouseId, int qty, String refType, Long refId);
}
