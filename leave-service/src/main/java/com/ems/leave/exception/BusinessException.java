package com.ems.leave.exception;

/**
 * Thrown when an operation violates a business rule (e.g. approving a leave
 * request that is not in PENDING state). Mapped to HTTP 409 (Conflict).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
