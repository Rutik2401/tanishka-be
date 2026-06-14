package com.tanishka.inventory.repo;

import com.tanishka.inventory.domain.StockBalance;
import com.tanishka.inventory.domain.StockBalanceId;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockBalanceRepository extends JpaRepository<StockBalance, StockBalanceId> {

    /** Pessimistic row lock to settle last-unit races during reserve/issue. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM StockBalance b WHERE b.variantId = :variantId AND b.warehouseId = :warehouseId")
    Optional<StockBalance> lock(@Param("variantId") Long variantId, @Param("warehouseId") Long warehouseId);

    List<StockBalance> findByVariantIdIn(List<Long> variantIds);
}
