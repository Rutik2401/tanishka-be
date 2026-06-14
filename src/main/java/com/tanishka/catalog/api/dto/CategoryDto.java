package com.tanishka.catalog.api.dto;

import com.tanishka.catalog.domain.Category;
import com.tanishka.common.i18n.Locales;

public record CategoryDto(
        Long id,
        Long parentId,
        String slug,
        String name,
        String nameEn,
        String nameMr,
        String kind,
        String iconUrl,
        int sortOrder
) {
    public static CategoryDto from(Category c) {
        return new CategoryDto(
                c.getId(), c.getParentId(), c.getSlug(),
                Locales.pick(c.getNameMr(), c.getNameEn()), c.getNameEn(), c.getNameMr(),
                c.getKind(), c.getIconUrl(), c.getSortOrder());
    }
}
