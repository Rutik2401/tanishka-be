package com.tanishka.orders.api.dto;

import com.tanishka.orders.domain.Order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrderSummaryDto(Long id, String orderNumber, String status, String paymentStatus,
                              BigDecimal grandTotal, int itemCount, OffsetDateTime createdAt) {

    public static OrderSummaryDto from(Order o) {
        return new OrderSummaryDto(o.getId(), o.getOrderNumber(), o.getStatus(), o.getPaymentStatus(),
                o.getGrandTotal(), o.getItems().size(), o.getCreatedAt());
    }
}
