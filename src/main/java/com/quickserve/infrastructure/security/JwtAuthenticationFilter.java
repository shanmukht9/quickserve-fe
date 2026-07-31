package com.quickserve.infrastructure.security;

import com.quickserve.infrastructure.security.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet filter that runs once per request and establishes the Spring Security
 * authentication context from a Bearer JWT.
 *
 * <p>Flow:
 * <ol>
 *   <li>Extract the {@code Authorization: Bearer <token>} header.</li>
 *   <li>Validate the token (signature + expiry).</li>
 *   <li>Confirm it is an <em>access</em> token (not a refresh token).</li>
 *   <li>Extract the userId and wrap it in a {@link UserPrincipal}.</li>
 *   <li>Store a {@link UsernamePasswordAuthenticationToken} in the
 *       {@link SecurityContextHolder}.</li>
 *   <li>Continue the filter chain — Spring Security's authorisation filter
 *       then decides whether the route is permitted.</li>
 * </ol>
 * </p>
 *
 * <p>Invalid or absent tokens are silently ignored here; the request simply
 * proceeds without an authenticated principal and Spring Security will reject
 * it if the route is protected.</p>
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log    = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest  request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain         filterChain
    ) throws ServletException, IOException {

        String token = extractBearerToken(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            tryAuthenticate(token, request);
        }

        filterChain.doFilter(request, response);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void tryAuthenticate(String token, HttpServletRequest request) {
        // Validate signature + expiry
        if (!jwtService.validateToken(token)) {
            log.debug("JWT validation failed for request to {}", request.getRequestURI());
            return;
        }

        // Reject refresh tokens presented on protected endpoints
        if (!jwtService.isAccessToken(token)) {
            log.debug("Non-access token presented on {}", request.getRequestURI());
            return;
        }

        UUID userId = jwtService.extractUserId(token);
        UserPrincipal principal = new UserPrincipal(userId);

        // Build Spring Security authentication object (no credentials needed)
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,                        // credentials — not needed
                        principal.getAuthorities()
                );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.debug("Authenticated user {} for request {}", userId, request.getRequestURI());
    }

    /** Parses {@code Authorization: Bearer <token>} and returns the raw token, or null. */
    private String extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith(BEARER)) {
            return header.substring(BEARER.length());
        }
        return null;
    }
}