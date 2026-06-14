package com.tanishka.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds {@code app.jwt.*} from application.yml / environment. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        long accessTtlMinutes,
        long refreshTtlDays,
        String issuer
) {}
