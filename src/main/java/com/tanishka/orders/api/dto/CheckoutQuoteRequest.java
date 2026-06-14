package com.tanishka.orders.api.dto;

public record CheckoutQuoteRequest(Long addressId, String deliveryMode, String couponCode) {
}
