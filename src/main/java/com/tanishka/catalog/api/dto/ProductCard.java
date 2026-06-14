package com.tanishka.catalog.api.dto;

import java.math.BigDecimal;

/**
 * Compact product projection for list/grid views and cross-module use
 * (e.g. the school class-catalog). Part of the catalog module's public contract.
 */
public record ProductCard(
        Long id,
        String slug,
        String name,
        BigDecimal price,
        boolean combo,
        String primaryImageUrl
) {}
