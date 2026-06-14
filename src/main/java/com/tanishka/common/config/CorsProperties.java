package com.tanishka.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds {@code app.cors.*}. */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(String allowedOrigins) {

    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isBlank()) {
            allowedOrigins = "http://localhost:3000";
        }
    }
}
