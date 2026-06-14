package com.tanishka.catalog.repo;

import com.tanishka.catalog.domain.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdOrderBySortOrderAsc(Long productId);

    /** Bulk fetch for list views (resolve primary image per product). */
    List<ProductImage> findByProductIdInAndPrimaryTrue(List<Long> productIds);
}
