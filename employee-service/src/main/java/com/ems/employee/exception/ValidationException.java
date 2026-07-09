package com.ems.employee.exception;

/**
 * Thrown for programmatic validation failures not covered by bean validation. Mapped to HTTP 400.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
