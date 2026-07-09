package com.ems.department.exception;

/**
 * Thrown when a business rule is violated (e.g. duplicate department name).
 * Maps to HTTP 409 (Conflict).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
