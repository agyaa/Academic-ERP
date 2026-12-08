package com.esd.academicerp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;

/**
 * The single JSON shape returned for EVERY error, so the frontend only has
 * to understand one format. No stack traces or internal details are ever put here.
 *
 * Example:
 * { "timestamp": "...", "status": 409, "error": "Conflict",
 *   "message": "This student is already registered as a TA for this course.",
 *   "path": "/api/faculty/ta-registrations" }
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors) {

    public static ApiError of(HttpStatus status, String message, String path) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, path, null);
    }

    public static ApiError withFieldErrors(HttpStatus status, String message, String path,
                                           Map<String, String> fieldErrors) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, path, fieldErrors);
    }
}
