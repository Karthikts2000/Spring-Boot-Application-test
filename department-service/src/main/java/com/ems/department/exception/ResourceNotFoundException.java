package com.ems.department.exception;

/**
 * Thrown when a requested resource cannot be found. Maps to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Convenience constructor producing a standard "not found" message.
     *
     * @param resourceName the resource type (e.g. "Department")
     * @param fieldName    the lookup field (e.g. "id")
     * @param fieldValue   the value that was searched for
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
