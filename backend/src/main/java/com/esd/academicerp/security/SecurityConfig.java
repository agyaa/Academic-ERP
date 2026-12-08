package com.esd.academicerp.security;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * All security rules in ONE place:
 *   - which URLs need login / which role
 *   - Google OAuth2 login
 *   - logout, CSRF protection, CORS (the React app runs on another port)
 *   - JSON 401 / 403 answers
 *
 * How a login works:
 *   React "Sign in" button -> browser goes to /oauth2/authorization/google
 *   -> Google login page -> Google redirects to /login/oauth2/code/google
 *   -> AppOidcUserService maps the email to a role -> a session cookie
 *   (JSESSIONID) is created -> we redirect the browser back to React.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AppOidcUserService appOidcUserService;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final String frontendUrl;

    public SecurityConfig(AppOidcUserService appOidcUserService,
                          RestAuthenticationEntryPoint authenticationEntryPoint,
                          RestAccessDeniedHandler accessDeniedHandler,
                          @Value("${app.frontend-url}") String frontendUrl) {
        this.appOidcUserService = appOidcUserService;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.frontendUrl = frontendUrl;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   ClientRegistrationRepository clientRegistrations) throws Exception {

        // Ask Google to show the account chooser every time ("prompt=select_account").
        // Without this, after logging out Google would silently log the same account in again,
        // which makes it impossible to demo the Admin and the Faculty accounts one after the other.
        DefaultOAuth2AuthorizationRequestResolver authorizationRequestResolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientRegistrations, "/oauth2/authorization");
        authorizationRequestResolver.setAuthorizationRequestCustomizer(customizer ->
                customizer.additionalParameters(params -> params.put("prompt", "select_account")));

        // CSRF: the server puts a token in a cookie called XSRF-TOKEN; the React
        // app must send it back in the X-XSRF-TOKEN header on every POST.
        // (A malicious site cannot read our cookie, so it cannot forge the header.)
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null); // create the cookie on every response

        http
            .cors(Customizer.withDefaults())   // uses the corsConfigurationSource bean below

            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfHandler))

            // ----- who may call what -----
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/faculty/**").hasRole("USER")
                .anyRequest().authenticated())

            // ----- Google login -----
            .oauth2Login(oauth -> oauth
                .authorizationEndpoint(endpoint -> endpoint
                        .authorizationRequestResolver(authorizationRequestResolver))
                .userInfoEndpoint(userInfo -> userInfo.oidcUserService(appOidcUserService))
                .successHandler((request, response, authentication) ->
                        response.sendRedirect(frontendUrl + "/dashboard"))
                .failureHandler((request, response, exception) -> {
                    String code = "login_failed";
                    if (exception instanceof OAuth2AuthenticationException oauthException) {
                        code = oauthException.getError().getErrorCode();   // e.g. not_registered
                    }
                    response.sendRedirect(frontendUrl + "/login?error="
                            + URLEncoder.encode(code, StandardCharsets.UTF_8));
                }))

            // ----- logout: POST /api/auth/logout -----
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK))
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"))

            // ----- JSON errors for 401 / 403 -----
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler));

        return http.build();
    }

    /** CORS: allow ONLY the React app's origin, and allow it to send the session cookie. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(frontendUrl));
        config.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "Accept", "X-XSRF-TOKEN"));
        config.setAllowCredentials(true);   // needed so the browser sends/accepts cookies

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
