package com.ems.leave.exception;

/**
 * Thrown when a requested resource (e.g. a leave request) cannot be found.
 * Mapped to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
