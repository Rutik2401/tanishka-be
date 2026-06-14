package com.tanishka.orders.api.dto;

import com.tanishka.orders.domain.OrderItem;

import java.math.BigDecimal;

public record OrderItemDto(Long id, Long variantId, String name, String sku, String size, int quantity,
                           int fulfilledQty, BigDecimal unitPrice, BigDecimal gstRate, BigDecimal taxAmount,
                           BigDecimal lineTotal) {

    public static OrderItemDto from(OrderItem i) {
        return new OrderItemDto(i.getId(), i.getVariantId(), i.getProductNameSnapshot(), i.getSkuSnapshot(),
                i.getSize(), i.getQuantity(), i.getFulfilledQty(), i.getUnitPrice(), i.getGstRate(),
                i.getTaxAmount(), i.getLineTotal());
    }
}
