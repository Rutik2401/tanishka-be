package com.tanishka.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/**
 * Error body inside the response envelope.
 * {@code messageLocalized} carries the user-facing translated string.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        String code,
        String message,
        String messageLocalized,
        Map<String, String> fields,
        String traceId
) {}
