package com.ems.leave.exception;

/**
 * Thrown for cross-field / semantic validation failures that Bean Validation
 * cannot express declaratively (e.g. endDate before startDate).
 * Mapped to HTTP 400 (Bad Request).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
