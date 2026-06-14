package com.tanishka.common.security;

import java.util.Set;
import java.util.UUID;

/**
 * Authenticated principal derived from a verified access token.
 * Carries the identity and the flattened permission set (authorities).
 */
public record AppUserPrincipal(
        UUID userId,
        String displayName,
        String userType,
        Long schoolId,
        Set<String> roles,
        Set<String> permissions
) {}
