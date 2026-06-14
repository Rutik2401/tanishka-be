package com.tanishka.catalog.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Create/update payload for categories (admin). */
public record CategoryRequest(
        @NotBlank String slug,
        @NotBlank String nameEn,
        @NotBlank String nameMr,
        @NotBlank
        @Pattern(regexp = "SCHOOL_UNIFORM|TEACHER_UNIFORM|STATIONERY|OTHER_GARMENT")
        String kind,
        Long parentId,
        String iconUrl,
        Integer sortOrder,
        Boolean active
) {
    public int sortOrderOrDefault() { return sortOrder == null ? 0 : sortOrder; }
    public boolean activeOrDefault() { return active == null || active; }
}
