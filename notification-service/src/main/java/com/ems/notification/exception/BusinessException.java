package com.ems.notification.exception;

/**
 * Thrown when a business rule is violated. Mapped to HTTP 409 (conflict).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
