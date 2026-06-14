package com.tanishka.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds {@code app.super-admin.*} used to bootstrap the first admin user. */
@ConfigurationProperties(prefix = "app.super-admin")
public record SuperAdminProperties(String email, String password) {}
