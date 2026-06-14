package com.tanishka.catalog.api.dto;

import com.tanishka.catalog.domain.Product;
import com.tanishka.catalog.domain.ProductVariant;

import java.math.BigDecimal;

public record VariantDto(
        Long id,
        String sku,
        String size,
        String color,
        BigDecimal price,
        boolean backorderEnabled
) {
    /** Effective price: variant override, else product base price. */
    public static VariantDto from(ProductVariant v, Product product) {
        BigDecimal price = v.getPrice() != null ? v.getPrice() : product.getBasePrice();
        return new VariantDto(v.getId(), v.getSku(), v.getSize(), v.getColor(), price, v.isBackorderEnabled());
    }
}
