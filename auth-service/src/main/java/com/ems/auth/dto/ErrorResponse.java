package com.ems.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized error body returned by {@code GlobalExceptionHandler}.
 * Shape: {@code {"timestamp","status","error","message","path"}} plus an
 * optional {@code fieldErrors} map for validation failures.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    /** Populated for validation errors: field name -> message. */
    private Map<String, String> fieldErrors;
}
