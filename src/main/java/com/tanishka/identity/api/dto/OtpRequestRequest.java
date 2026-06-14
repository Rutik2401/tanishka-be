package com.tanishka.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Request body for {@code POST /auth/otp/request}. */
public record OtpRequestRequest(
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "must be a valid 10-digit Indian mobile")
        String mobile,

        @Pattern(regexp = "SMS|WHATSAPP", message = "must be SMS or WHATSAPP")
        String channel
) {
    public String channelOrDefault() {
        return (channel == null || channel.isBlank()) ? "SMS" : channel;
    }
}
