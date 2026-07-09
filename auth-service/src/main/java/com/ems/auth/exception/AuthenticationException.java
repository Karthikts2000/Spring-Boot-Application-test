package com.ems.auth.exception;

/**
 * Thrown when authentication fails (bad credentials, invalid token).
 * Maps to HTTP 401. Distinct from Spring Security's own
 * {@code org.springframework.security.core.AuthenticationException}.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
