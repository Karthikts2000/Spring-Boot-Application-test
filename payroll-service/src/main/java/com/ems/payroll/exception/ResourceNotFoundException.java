package com.ems.payroll.exception;

/**
 * Thrown when a requested resource (e.g. a payroll record) cannot be found.
 * Mapped to HTTP 404 by {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
