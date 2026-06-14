package com.tanishka.catalog.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

/** Create payload for a product variant (SKU). */
public record VariantRequest(
        @NotBlank String sku,
        @NotBlank String size,
        String color,
        @DecimalMin("0.0") BigDecimal price
) {}
