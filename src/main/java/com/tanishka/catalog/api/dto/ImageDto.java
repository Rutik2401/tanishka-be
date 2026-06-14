package com.tanishka.catalog.api.dto;

import com.tanishka.catalog.domain.ProductImage;
import com.tanishka.common.i18n.Locales;

public record ImageDto(Long id, String url, String alt, boolean primary, int sortOrder) {
    public static ImageDto from(ProductImage i) {
        return new ImageDto(i.getId(), i.getUrl(), Locales.pick(i.getAltMr(), i.getAltEn()),
                i.isPrimary(), i.getSortOrder());
    }
}
