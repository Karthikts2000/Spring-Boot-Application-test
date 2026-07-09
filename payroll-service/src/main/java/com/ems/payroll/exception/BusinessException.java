package com.ems.payroll.exception;

/**
 * Thrown when a business rule is violated (e.g. duplicate payroll for a month).
 * Mapped to HTTP 409 by {@link GlobalExceptionHandler}.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
