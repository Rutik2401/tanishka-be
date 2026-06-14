package com.tanishka.school.api.dto;

import com.tanishka.catalog.api.dto.ProductCard;

import java.util.List;

/**
 * Approved catalogue for a school + class. The uniform set (combo) is surfaced
 * separately as the hero; individual approved items follow (docs/12 §11).
 */
public record ClassCatalog(
        SchoolSummary school,
        String classLabel,
        ProductCard uniformSet,
        List<ApprovedItem> approvedItems
) {
    public record ApprovedItem(ProductCard product, boolean mandatory) {}
}
