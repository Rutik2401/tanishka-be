package com.tanishka.orders.api.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusUpdateRequest(@NotBlank String toStatus, String reason) {
}
