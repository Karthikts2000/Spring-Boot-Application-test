package com.ems.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the gateway can validate and read claims from tokens signed with the
 * shared secret, and rejects tampered/expired tokens.
 */
class JwtServiceTest {

    private static final String SECRET =
            "ZmQ5Q2h1c3RlckVtc1N1cGVyU2VjcmV0S2V5Rm9ySldUU2lnbmluZ0hTMjU2MTIzNDU2Nzg5MA==";

    private final JwtService jwtService = new JwtService(SECRET);

    private String token(long ttlMillis, String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject("alice")
                .claim("role", role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + ttlMillis))
                .signWith(key)
                .compact();
    }

    @Test
    void validTokenIsAcceptedAndClaimsReadable() {
        String jwt = token(60_000, "ADMIN");

        assertThat(jwtService.isValid(jwt)).isTrue();
        assertThat(jwtService.extractUsername(jwt)).isEqualTo("alice");
        assertThat(jwtService.extractRole(jwt)).isEqualTo("ADMIN");
    }

    @Test
    void expiredTokenIsRejected() {
        String jwt = token(-1_000, "HR");
        assertThat(jwtService.isValid(jwt)).isFalse();
    }

    @Test
    void garbageTokenIsRejected() {
        assertThat(jwtService.isValid("not-a-jwt")).isFalse();
    }
}
