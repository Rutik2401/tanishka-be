package com.tanishka.common.error;

import java.util.Map;

/**
 * Domain/application exception carrying a stable {@link ErrorCode}.
 * Services throw this; {@link GlobalExceptionHandler} renders the envelope.
 */
public class ApiException extends RuntimeException {

    private final ErrorCode code;
    private final transient Map<String, String> fields;

    public ApiException(ErrorCode code, String message) {
        this(code, message, null);
    }

    public ApiException(ErrorCode code, String message, Map<String, String> fields) {
        super(message);
        this.code = code;
        this.fields = fields;
    }

    public ErrorCode code() {
        return code;
    }

    public Map<String, String> fields() {
        return fields;
    }

    // --- Convenience factories ---
    public static ApiException notFound(String message) {
        return new ApiException(ErrorCode.NOT_FOUND, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(ErrorCode.CONFLICT, message);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(ErrorCode.FORBIDDEN, message);
    }

    public static ApiException validation(String message, Map<String, String> fields) {
        return new ApiException(ErrorCode.VALIDATION_ERROR, message, fields);
    }
}
