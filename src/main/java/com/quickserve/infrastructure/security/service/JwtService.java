package com.quickserve.infrastructure.security.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Central JWT service responsible for the full token lifecycle:
 *
 * <ul>
 *   <li>Generating access tokens (short-lived)</li>
 *   <li>Generating refresh tokens (long-lived)</li>
 *   <li>Validating tokens (signature + expiry)</li>
 *   <li>Extracting the userId claim</li>
 *   <li>Distinguishing access tokens from refresh tokens</li>
 * </ul>
 *
 * <p>Both token types use HS256.  A custom {@code typ} claim is embedded so
 * the filter can reject an access token presented as a refresh token and
 * vice-versa.</p>
 *
 * <p>Configuration via {@code application.yml}:
 * <pre>
 * jwt:
 *   secret: &lt;at-least-32-character-secret&gt;
 *   access-token-expiry-ms: 900000        # 15 minutes
 *   refresh-token-expiry-ms: 2592000000   # 30 days
 * </pre>
 * </p>
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    /** Custom claim key that distinguishes token types. */
    private static final String CLAIM_TOKEN_TYPE = "typ";
    private static final String TYPE_ACCESS      = "access";
    private static final String TYPE_REFRESH     = "refresh";

    private final SecretKey signingKey;
    private final long      accessTokenExpiryMs;
    private final long      refreshTokenExpiryMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiry-ms:900000}") long accessTokenExpiryMs,
            @Value("${jwt.refresh-token-expiry-ms:2592000000}") long refreshTokenExpiryMs
    ) {
        // JJWT requires at least 256 bits (32 bytes) for HS256
        this.signingKey           = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiryMs  = accessTokenExpiryMs;
        this.refreshTokenExpiryMs = refreshTokenExpiryMs;
    }

    // ── Token generation ──────────────────────────────────────────────────────

    /**
     * Generates a short-lived access token for the given user.
     *
     * @param userId the user's UUID stored in the {@code sub} claim
     * @return signed JWT string
     */
    public String generateAccessToken(UUID userId) {
        return buildToken(userId, accessTokenExpiryMs, TYPE_ACCESS);
    }

    /**
     * Generates a long-lived refresh token for the given user.
     *
     * @param userId the user's UUID stored in the {@code sub} claim
     * @return signed JWT string
     */
    public String generateRefreshToken(UUID userId) {
        return buildToken(userId, refreshTokenExpiryMs, TYPE_REFRESH);
    }

    // ── Token inspection ──────────────────────────────────────────────────────

    /**
     * Extracts the userId from the {@code sub} claim.
     * Assumes the token has already been validated.
     *
     * @param token a valid JWT string
     * @return the user's UUID
     */
    public UUID extractUserId(String token) {
        String subject = parseClaims(token).getSubject();
        return UUID.fromString(subject);
    }

    /**
     * Validates the token's signature and expiry.
     *
     * @param token JWT string
     * @return {@code true} if valid; {@code false} otherwise
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("JWT expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.debug("JWT unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.debug("JWT malformed: {}", e.getMessage());
        } catch (SecurityException e) {
            log.debug("JWT signature invalid: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.debug("JWT claims empty: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Returns {@code true} if the token carries a {@code typ=access} claim.
     * Does NOT re-validate the token — call {@link #validateToken} first.
     */
    public boolean isAccessToken(String token) {
        return TYPE_ACCESS.equals(extractTokenType(token));
    }

    /**
     * Returns {@code true} if the token carries a {@code typ=refresh} claim.
     * Does NOT re-validate the token — call {@link #validateToken} first.
     */
    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(extractTokenType(token));
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private String buildToken(UUID userId, long expiryMs, String tokenType) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(userId.toString())
                .claim(CLAIM_TOKEN_TYPE, tokenType)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiryMs))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private String extractTokenType(String token) {
        try {
            return parseClaims(token).get(CLAIM_TOKEN_TYPE, String.class);
        } catch (Exception e) {
            return null;
        }
    }
}