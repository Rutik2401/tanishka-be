package com.tanishka.catalog.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Add an image to a product by storage URL. Multipart upload + server-side
 * re-encoding via the object-storage pipeline is a dedicated later task.
 */
public record ImageRequest(
        @NotBlank String url,
        String altEn,
        String altMr,
        Boolean primary,
        Integer sortOrder
) {
    public boolean primaryOrDefault() { return primary != null && primary; }
    public int sortOrderOrDefault() { return sortOrder == null ? 0 : sortOrder; }
}
