package com.tanishka.orders.api.dto;

import com.tanishka.orders.domain.OrderStatusHistory;

import java.time.OffsetDateTime;

public record TrackEvent(String status, String fromStatus, String reason, OffsetDateTime at) {

    public static TrackEvent from(OrderStatusHistory h) {
        return new TrackEvent(h.getToStatus(), h.getFromStatus(), h.getReason(), h.getCreatedAt());
    }
}
