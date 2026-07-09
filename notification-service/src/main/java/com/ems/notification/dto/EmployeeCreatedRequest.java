package com.ems.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for the employee-created event endpoint.
 */
@Schema(description = "Payload published by employee-service when a new employee is created")
public record EmployeeCreatedRequest(

        @Schema(example = "101")
        @NotNull(message = "employeeId is required")
        Long employeeId,

        @Schema(example = "EMP-101")
        @NotBlank(message = "employeeCode is required")
        String employeeCode,

        @Schema(example = "Jane Doe")
        @NotBlank(message = "name is required")
        String name,

        @Schema(example = "jane.doe@ems.com")
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email
) {
}
