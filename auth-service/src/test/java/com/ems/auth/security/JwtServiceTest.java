package com.ems.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    // 64+ char secret so HS256 has enough key material.
    private static final String SECRET =
            "ZW1zLWF1dGgtc2VydmljZS1zdXBlci1zZWNyZXQta2V5LWZvci1qd3Qtc2lnbmluZy10ZXN0";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 3600000L);
    }

    @Test
    void generateAndValidate_roundtrip() {
        String token = jwtService.generateToken("admin", "ADMIN");

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
        assertThat(jwtService.extractRole(token)).isEqualTo("ADMIN");
        assertThat(jwtService.isTokenValid(token, "admin")).isTrue();
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    void isTokenValid_wrongUsername_returnsFalse() {
        String token = jwtService.generateToken("admin", "ADMIN");
        assertThat(jwtService.isTokenValid(token, "someoneelse")).isFalse();
    }

    @Test
    void isTokenValid_malformedToken_returnsFalse() {
        assertThat(jwtService.isTokenValid("not-a-real-token", "admin")).isFalse();
        assertThat(jwtService.isTokenValid("not-a-real-token")).isFalse();
    }

    @Test
    void expiredToken_isInvalid() {
        // Negative expiration => token already expired.
        JwtService shortLived = new JwtService(SECRET, -1000L);
        String token = shortLived.generateToken("admin", "ADMIN");
        assertThat(shortLived.isTokenValid(token, "admin")).isFalse();
    }
}
