package com.tanishka.identity.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Request body for {@code POST /auth/refresh} and {@code POST /auth/logout}. */
public record RefreshRequest(@NotBlank String refreshToken) {}
