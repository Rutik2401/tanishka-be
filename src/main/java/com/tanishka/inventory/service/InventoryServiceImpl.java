package com.tanishka.inventory.service;

import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.common.security.CurrentUser;
import com.tanishka.inventory.domain.StockBalance;
import com.tanishka.inventory.domain.StockLedger;
import com.tanishka.inventory.repo.StockBalanceRepository;
import com.tanishka.inventory.repo.StockLedgerRepository;
import com.tanishka.inventory.repo.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final StockBalanceRepository balances;
    private final StockLedgerRepository ledger;
    private final WarehouseRepository warehouses;

    public InventoryServiceImpl(StockBalanceRepository balances, StockLedgerRepository ledger,
                                WarehouseRepository warehouses) {
        this.balances = balances;
        this.ledger = ledger;
        this.warehouses = warehouses;
    }

    @Override
    @Transactional(readOnly = true)
    public Long defaultWarehouseId() {
        return warehouses.findByCode("MAIN")
                .orElseThrow(() -> new IllegalStateException("MAIN warehouse missing — check seed"))
                .getId();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Integer> availability(List<Long> variantIds, Long warehouseId) {
        Map<Long, Integer> result = new HashMap<>();
        if (variantIds == null || variantIds.isEmpty()) return result;
        for (StockBalance b : balances.findByVariantIdIn(variantIds)) {
            if (b.getWarehouseId().equals(warehouseId)) {
                result.put(b.getVariantId(), b.available());
            }
        }
        // Variants with no balance row → 0 available.
        for (Long id : variantIds) result.putIfAbsent(id, 0);
        return result;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void reserve(Long variantId, Long warehouseId, int qty, String refType, Long refId) {
        StockBalance b = lockOrCreate(variantId, warehouseId);
        if (b.available() < qty) {
            throw new ApiException(ErrorCode.OUT_OF_STOCK,
                    "Insufficient stock for variant " + variantId + " (need " + qty + ", have " + b.available() + ")");
        }
        b.reserve(qty);
        writeLedger(variantId, warehouseId, "ALLOCATE", qty, b.available(), refType, refId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void release(Long variantId, Long warehouseId, int qty, String refType, Long refId) {
        StockBalance b = lockOrCreate(variantId, warehouseId);
        b.release(qty);
        writeLedger(variantId, warehouseId, "DEALLOCATE", qty, b.available(), refType, refId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void issue(Long variantId, Long warehouseId, int qty, String refType, Long refId) {
        StockBalance b = lockOrCreate(variantId, warehouseId);
        b.issueReserved(qty);
        writeLedger(variantId, warehouseId, "STOCK_OUT", -qty, b.getOnHandQty(), refType, refId);
    }

    private StockBalance lockOrCreate(Long variantId, Long warehouseId) {
        return balances.lock(variantId, warehouseId)
                .orElseGet(() -> balances.save(new StockBalance(variantId, warehouseId)));
    }

    private void writeLedger(Long variantId, Long warehouseId, String type, int qty,
                             int balanceAfter, String refType, Long refId) {
        UUID actor = CurrentUser.get().map(p -> p.userId()).orElse(null);
        ledger.save(new StockLedger(variantId, warehouseId, type, qty, balanceAfter, refType, refId, actor));
    }
}
