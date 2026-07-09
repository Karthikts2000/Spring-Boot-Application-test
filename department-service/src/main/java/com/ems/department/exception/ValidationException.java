package com.ems.department.exception;

/**
 * Thrown for domain-level validation failures not covered by bean validation.
 * Maps to HTTP 400 (Bad Request).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
