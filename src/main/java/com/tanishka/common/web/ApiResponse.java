package com.tanishka.common.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tanishka.common.error.ApiError;

/**
 * Standard response envelope used by every endpoint.
 * See docs/10-api-design.md §1.
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(boolean success, T data, PageMeta meta, ApiError error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null);
    }

    public static <T> ApiResponse<T> ok(T data, PageMeta meta) {
        return new ApiResponse<>(true, data, meta, null);
    }

    public static ApiResponse<Object> fail(ApiError error) {
        return new ApiResponse<>(false, null, null, error);
    }
}
