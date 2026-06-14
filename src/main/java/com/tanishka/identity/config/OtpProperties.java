package com.tanishka.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds {@code app.otp.*}. */
@ConfigurationProperties(prefix = "app.otp")
public record OtpProperties(
        String provider,
        int length,
        long ttlSeconds,
        int maxAttempts
) {
    public OtpProperties {
        if (provider == null || provider.isBlank()) provider = "console";
        if (length <= 0) length = 6;
        if (ttlSeconds <= 0) ttlSeconds = 300;
        if (maxAttempts <= 0) maxAttempts = 5;
    }
}
