package com.ems.payroll.exception;

/**
 * Thrown when domain-level validation fails (beyond bean validation).
 * Mapped to HTTP 400 by {@link GlobalExceptionHandler}.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
