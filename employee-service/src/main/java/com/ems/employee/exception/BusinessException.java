package com.ems.employee.exception;

/**
 * Thrown when a business rule is violated (e.g. duplicate email). Mapped to HTTP 409.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
