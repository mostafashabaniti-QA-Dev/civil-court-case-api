package com.mostafashaban.civilcourt.web.error;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * The single JSON error shape used by every endpoint, including 401 and 403.
 *
 * <pre>
 * {
 *   "timestamp": "2026-01-14T09:31:02.114",
 *   "status": 403,
 *   "error": "FORBIDDEN",
 *   "message": "You are not allowed to read this case",
 *   "path": "/api/cases/3",
 *   "fieldErrors": { "subject": "must not be blank" }
 * }
 * </pre>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), status, error, message, path, null);
    }

    public static ApiError validation(String message, String path, Map<String, String> fieldErrors) {
        return new ApiError(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), 400, "BAD_REQUEST", message, path, fieldErrors);
    }
}
