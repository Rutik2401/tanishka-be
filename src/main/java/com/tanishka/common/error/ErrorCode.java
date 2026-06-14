package com.tanishka.common.error;

import org.springframework.http.HttpStatus;

/**
 * Stable, machine-readable error codes mapped to HTTP statuses.
 * See docs/10-api-design.md §6.
 */
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    CONFLICT(HttpStatus.CONFLICT),
    OUT_OF_STOCK(HttpStatus.CONFLICT),
    INVALID_STATE_TRANSITION(HttpStatus.CONFLICT),
    CREDIT_LIMIT_EXCEEDED(HttpStatus.UNPROCESSABLE_ENTITY),
    COUPON_INVALID(HttpStatus.UNPROCESSABLE_ENTITY),
    PAYMENT_FAILED(HttpStatus.UNPROCESSABLE_ENTITY),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }

    /** i18n message key for this code (resolved by MessageService). */
    public String messageKey() {
        return "error." + name();
    }
}
