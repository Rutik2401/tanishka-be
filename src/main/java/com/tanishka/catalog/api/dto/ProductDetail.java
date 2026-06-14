package com.tanishka.catalog.api.dto;

import com.tanishka.catalog.domain.Product;
import com.tanishka.common.i18n.Locales;

import java.math.BigDecimal;
import java.util.List;

/** Full product detail for the product page. */
public record ProductDetail(
        Long id,
        String slug,
        String productCode,
        String name,
        String nameEn,
        String nameMr,
        String description,
        String gender,
        BigDecimal basePrice,
        BigDecimal gstRate,
        boolean combo,
        Long categoryId,
        Long sizeChartId,
        List<ImageDto> images,
        List<VariantDto> variants
) {
    public static ProductDetail from(Product p, List<ImageDto> images, List<VariantDto> variants) {
        return new ProductDetail(
                p.getId(), p.getSlug(), p.getProductCode(),
                Locales.pick(p.getNameMr(), p.getNameEn()), p.getNameEn(), p.getNameMr(),
                Locales.pick(p.getDescriptionMr(), p.getDescriptionEn()),
                p.getGender(), p.getBasePrice(), p.getGstRate(), p.isCombo(),
                p.getCategoryId(), p.getSizeChartId(), images, variants);
    }
}
