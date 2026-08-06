package com.centralhospital.common.dto;

import java.time.Instant;

/** Standard success envelope for single-resource responses. Mirrors the frontend's ApiResponse<T> model. */
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {

    public static <T> ApiResponse<T> of(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }

    public static <T> ApiResponse<T> ok(T data) {
        return of("OK", data);
    }
}
