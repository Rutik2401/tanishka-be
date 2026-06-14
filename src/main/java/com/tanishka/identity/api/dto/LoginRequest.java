package com.tanishka.identity.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Request body for {@code POST /auth/login} (staff/admin). */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {}
