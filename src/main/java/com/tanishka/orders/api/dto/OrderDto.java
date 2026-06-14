package com.tanishka.orders.api.dto;

import com.tanishka.orders.domain.Order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderDto(Long id, String orderNumber, String orderType, String status, String paymentStatus,
                       String paymentMethod, String deliveryMode, Long addressId, Long schoolId, String classLabel,
                       BigDecimal subtotal, BigDecimal discount, BigDecimal taxTotal, BigDecimal grandTotal,
                       String notes, OffsetDateTime createdAt, List<OrderItemDto> items) {

    public static OrderDto from(Order o) {
        return new OrderDto(o.getId(), o.getOrderNumber(), o.getOrderType(), o.getStatus(), o.getPaymentStatus(),
                o.getPaymentMethod(), o.getDeliveryMode(), o.getAddressId(), o.getSchoolId(), o.getClassLabel(),
                o.getSubtotal(), o.getDiscount(), o.getTaxTotal(), o.getGrandTotal(), o.getNotes(), o.getCreatedAt(),
                o.getItems().stream().map(OrderItemDto::from).toList());
    }
}
