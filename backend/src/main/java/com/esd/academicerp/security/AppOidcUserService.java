package com.esd.academicerp.security;

import com.esd.academicerp.entity.AppUser;
import com.esd.academicerp.repository.AppUserRepository;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

/**
 * THE bridge between Google and our own roles.
 *
 * Spring's OidcUserService talks to Google and tells us WHO logged in
 * (email, name). Google knows nothing about our roles, so after Google
 * confirms the identity we look the email up in our app_users table:
 *   - not found       -> login is rejected ("not_registered")
 *   - found           -> the user gets ROLE_ADMIN or ROLE_USER
 * Spring Security then uses that role for every later request.
 */
@Service
public class AppOidcUserService extends OidcUserService {

    private final AppUserRepository appUserRepository;

    public AppOidcUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. Let Spring fetch the verified identity from Google.
        OidcUser googleUser = super.loadUser(userRequest);

        // 2. Only trust the email if Google says it is verified.
        String email = googleUser.getEmail();
        if (email == null || !Boolean.TRUE.equals(googleUser.getEmailVerified())) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_unverified"), "The Google account has no verified email.");
        }

        // 3. Our own mapping: is this email allowed in, and with which role?
        AppUser appUser = appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new OAuth2AuthenticationException(
                        new OAuth2Error("not_registered"),
                        "No application role is assigned to " + email));

        // 4. Build the logged-in user object with our role as its authority.
        List<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_" + appUser.getRole().name()));
        return new DefaultOidcUser(authorities, googleUser.getIdToken(), googleUser.getUserInfo(), "email");
    }
}
