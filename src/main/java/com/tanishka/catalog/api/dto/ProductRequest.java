package com.tanishka.catalog.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/** Create/update payload for products (admin). */
public record ProductRequest(
        @NotNull Long categoryId,
        @NotBlank String productCode,
        @NotBlank String slug,
        @NotBlank String nameEn,
        @NotBlank String nameMr,
        String descriptionEn,
        String descriptionMr,
        @Pattern(regexp = "BOY|GIRL|UNISEX|MALE|FEMALE") String gender,
        @NotNull @DecimalMin("0.0") BigDecimal basePrice,
        String hsnCode,
        @DecimalMin("0.0") BigDecimal gstRate,
        Boolean combo,
        Boolean active,
        Long sizeChartId
) {
    public BigDecimal gstRateOrDefault() { return gstRate == null ? new BigDecimal("5.00") : gstRate; }
    public boolean comboOrDefault() { return combo != null && combo; }
    public boolean activeOrDefault() { return active == null || active; }
}
