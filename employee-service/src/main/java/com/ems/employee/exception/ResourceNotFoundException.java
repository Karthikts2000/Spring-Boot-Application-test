package com.ems.employee.exception;

/**
 * Thrown when a requested resource cannot be located. Mapped to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /** Convenience constructor producing a uniform "&lt;resource&gt; not found with &lt;field&gt;: &lt;value&gt;" message. */
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(String.format("%s not found with %s: %s", resource, field, value));
    }
}
