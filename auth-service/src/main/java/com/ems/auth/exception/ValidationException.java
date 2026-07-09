package com.ems.auth.exception;

/**
 * Thrown when input fails a custom validation check. Maps to HTTP 400.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
