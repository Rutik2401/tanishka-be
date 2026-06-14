package com.tanishka.orders.api.dto;

import java.math.BigDecimal;

public record CartItemDto(Long id, Long variantId, String name, String sku, String size, BigDecimal unitPrice,
                          int quantity, BigDecimal lineTotal) {
}
