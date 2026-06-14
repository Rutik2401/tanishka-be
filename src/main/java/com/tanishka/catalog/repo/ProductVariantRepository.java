package com.tanishka.catalog.repo;

import com.tanishka.catalog.domain.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    List<ProductVariant> findByProductIdAndActiveTrueOrderBySizeAsc(Long productId);

    List<ProductVariant> findByProductId(Long productId);

    boolean existsBySku(String sku);
}
