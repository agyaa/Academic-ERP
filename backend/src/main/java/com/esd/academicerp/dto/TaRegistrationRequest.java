package com.esd.academicerp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * JSON body of POST /api/faculty/ta-registrations.
 * The faculty member is NOT part of the request: the server takes it from
 * the logged-in Google account, so nobody can act as another faculty member.
 */
public record TaRegistrationRequest(
        @NotNull(message = "studentId is required")
        @Positive(message = "studentId must be a positive number")
        Long studentId,

        @NotNull(message = "courseId is required")
        @Positive(message = "courseId must be a positive number")
        Long courseId) {
}
