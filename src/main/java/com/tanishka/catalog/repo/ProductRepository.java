package com.tanishka.catalog.repo;

import com.tanishka.catalog.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    boolean existsByProductCode(String productCode);

    boolean existsBySlug(String slug);

    /**
     * Storefront listing with optional filters. Nulls mean "no filter".
     * Active products only.
     */
    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true
              AND (:categoryId IS NULL OR p.categoryId = :categoryId)
              AND (:gender     IS NULL OR p.gender = :gender)
              AND (:minPrice   IS NULL OR p.basePrice >= :minPrice)
              AND (:maxPrice   IS NULL OR p.basePrice <= :maxPrice)
            """)
    Page<Product> filter(@Param("categoryId") Long categoryId,
                         @Param("gender") String gender,
                         @Param("minPrice") BigDecimal minPrice,
                         @Param("maxPrice") BigDecimal maxPrice,
                         Pageable pageable);

    /**
     * Phase 1 full-text search over the maintained {@code search_tsv} column,
     * falling back to trigram name match for short/partial queries.
     */
    @Query(value = """
            SELECT * FROM products p
            WHERE p.is_active = true
              AND (p.search_tsv @@ plainto_tsquery('simple', :q)
                   OR p.name_en ILIKE '%' || :q || '%'
                   OR p.name_mr ILIKE '%' || :q || '%')
            ORDER BY ts_rank(p.search_tsv, plainto_tsquery('simple', :q)) DESC
            """, nativeQuery = true)
    List<Product> search(@Param("q") String q, Pageable pageable);
}
