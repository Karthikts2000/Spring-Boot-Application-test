package com.ems.department.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Inbound payload for creating or updating a department.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload for creating or updating a department")
public class DepartmentRequest {

    @NotBlank(message = "Department name is required")
    @Size(max = 100, message = "Department name must not exceed 100 characters")
    @Schema(description = "Unique name of the department", example = "Engineering")
    private String departmentName;

    @Size(max = 100, message = "Manager name must not exceed 100 characters")
    @Schema(description = "Name of the department manager", example = "Jane Smith")
    private String managerName;

    @Size(max = 100, message = "Location must not exceed 100 characters")
    @Schema(description = "Location of the department", example = "Building A, Floor 3")
    private String location;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(description = "Description of the department", example = "Handles product engineering and platform development")
    private String description;
}
