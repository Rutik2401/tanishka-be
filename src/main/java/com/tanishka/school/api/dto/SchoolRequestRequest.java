package com.tanishka.school.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Lead capture body for {@code POST /schools/requests} ("request to add my school"). */
public record SchoolRequestRequest(
        @NotBlank String schoolName,
        String village,
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "must be a valid 10-digit Indian mobile")
        String phone,
        String name,
        String message
) {}
