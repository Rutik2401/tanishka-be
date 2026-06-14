package com.tanishka.orders.api.dto;

import jakarta.validation.constraints.NotBlank;

// addressId is optional in Phase 1 (no saved-address CRUD yet); address_id is
// nullable in the schema. The delivery address may be captured in `notes`.
public record PlaceOrderRequest(Long addressId, @NotBlank String deliveryMode,
                                @NotBlank String paymentMethod, String couponCode, String notes) {
}
