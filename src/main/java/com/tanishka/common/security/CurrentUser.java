package com.tanishka.common.security;

import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/** Convenience accessor for the authenticated principal in the current request. */
public final class CurrentUser {

    private CurrentUser() {}

    public static Optional<AppUserPrincipal> get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal p) {
            return Optional.of(p);
        }
        return Optional.empty();
    }

    public static AppUserPrincipal require() {
        return get().orElseThrow(() ->
                new ApiException(ErrorCode.UNAUTHENTICATED, "Authentication required"));
    }
}
