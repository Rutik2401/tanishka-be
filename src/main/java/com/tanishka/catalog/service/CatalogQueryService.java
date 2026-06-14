package com.tanishka.catalog.service;

import com.tanishka.catalog.api.dto.ProductCard;
import com.tanishka.catalog.api.dto.SellableVariant;

import java.util.List;
import java.util.Map;

/**
 * Public read contract of the catalog module for use by other modules
 * (e.g. school drill-down, orders/cart). Depend on this interface, never on
 * catalog entities.
 */
public interface CatalogQueryService {

    /** Resolve product cards for the given ids, preserving the input order. */
    List<ProductCard> cardsByIds(List<Long> productIds);

    /**
     * Resolve sellable info (effective price, gst rate, name/sku/size snapshot)
     * for the given variant ids. Missing/inactive variants are omitted.
     */
    Map<Long, SellableVariant> sellableVariants(List<Long> variantIds);
}
