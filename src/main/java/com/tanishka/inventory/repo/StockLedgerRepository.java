package com.tanishka.inventory.repo;

import com.tanishka.inventory.domain.StockLedger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLedgerRepository extends JpaRepository<StockLedger, Long> {
}
