package com.esd.academicerp.dto;

/** Who is logged in (returned by GET /api/auth/me). role is "ADMIN" or "USER". */
public record CurrentUserResponse(String email, String name, String role) {
}
