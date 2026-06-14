package com.tanishka.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Request body for {@code POST /auth/otp/verify}. fullName is used on first signup. */
public record OtpVerifyRequest(
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "must be a valid 10-digit Indian mobile")
        String mobile,

        @NotBlank
        @Pattern(regexp = "^\\d{6}$", message = "must be a 6-digit code")
        String code,

        String fullName
) {}
