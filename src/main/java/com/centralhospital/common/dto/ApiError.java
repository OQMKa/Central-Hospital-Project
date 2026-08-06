package com.centralhospital.common.dto;

import java.time.Instant;
import java.util.List;

/** Standard error envelope. Mirrors the frontend's ApiError model. */
public record ApiError(
        boolean success,
        String message,
        String errorCode,
        int status,
        String path,
        Instant timestamp,
        List<FieldError> fieldErrors
) {
    public record FieldError(String field, String message) {}

    public static ApiError of(String message, String errorCode, int status, String path) {
        return new ApiError(false, message, errorCode, status, path, Instant.now(), null);
    }

    public static ApiError withFieldErrors(String message, String errorCode, int status, String path, List<FieldError> fieldErrors) {
        return new ApiError(false, message, errorCode, status, path, Instant.now(), fieldErrors);
    }
}
