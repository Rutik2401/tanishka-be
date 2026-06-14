package com.tanishka.catalog.api.dto;

import java.math.BigDecimal;

/**
 * Pricing + snapshot info for a variant, used by the orders module to build
 * priced carts and order-item snapshots. Part of the catalog public contract.
 */
public record SellableVariant(
        Long variantId,
        Long productId,
        String productName,
        String sku,
        String size,
        BigDecimal unitPrice,
        BigDecimal gstRate,
        boolean active
) {}
