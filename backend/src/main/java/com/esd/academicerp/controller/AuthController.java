package com.esd.academicerp.controller;

import com.esd.academicerp.dto.CurrentUserResponse;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tells the frontend who is logged in. (Logging in/out themselves are handled
 * by Spring Security: /oauth2/authorization/google and POST /api/auth/logout.)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** GET /api/auth/me - 200 with the user if logged in, 401 otherwise (SecurityConfig). */
    @GetMapping("/me")
    public CurrentUserResponse me(@AuthenticationPrincipal OidcUser principal) {
        // Authorities look like "ROLE_ADMIN" / "ROLE_USER"; the frontend wants "ADMIN" / "USER".
        String role = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.replace("ROLE_", ""))
                .findFirst()
                .orElse("NONE");
        return new CurrentUserResponse(principal.getEmail(), principal.getFullName(), role);
    }
}
