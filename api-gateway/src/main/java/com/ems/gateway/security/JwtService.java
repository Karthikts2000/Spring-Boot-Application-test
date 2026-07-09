package com.ems.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Validates and reads claims from JWTs issued by the auth-service.
 *
 * <p>The gateway performs <em>local</em> HS256 validation using the same shared
 * secret as auth-service. This avoids a network round-trip to auth-service on
 * every request while still guaranteeing the token was signed by a trusted
 * issuer and has not expired. The secret MUST be identical to
 * {@code JWT_SECRET} in auth-service.</p>
 */
@Component
public class JwtService {

    private final SecretKey signingKey;

    public JwtService(@Value("${ems.security.jwt.secret}") String secret) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Verifies the token signature and expiry. Throws a
     * {@link io.jsonwebtoken.JwtException} subclass on any problem.
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * @return {@code true} when the token is well-formed, correctly signed and
     * not expired.
     */
    public boolean isValid(String token) {
        try {
            return parse(token).getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    public String extractRole(String token) {
        Object role = parse(token).get("role");
        return role != null ? role.toString() : "";
    }
}
