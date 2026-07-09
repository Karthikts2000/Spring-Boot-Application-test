package com.ems.notification.exception;

/**
 * Thrown when input fails a domain-level validation check. Mapped to HTTP 400.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
