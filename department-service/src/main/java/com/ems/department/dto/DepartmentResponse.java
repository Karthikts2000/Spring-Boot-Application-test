package com.ems.department.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Outbound representation of a department.
 *
 * <p>NOTE: This contract is consumed by other services (e.g. employee-service
 * via Feign at {@code GET /departments/{id}}). Keep the field set stable.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response payload representing a department")
public class DepartmentResponse {

    @Schema(description = "Unique identifier of the department", example = "1")
    private Long id;

    @Schema(description = "Unique name of the department", example = "Engineering")
    private String departmentName;

    @Schema(description = "Name of the department manager", example = "Jane Smith")
    private String managerName;

    @Schema(description = "Location of the department", example = "Building A, Floor 3")
    private String location;

    @Schema(description = "Description of the department", example = "Handles product engineering")
    private String description;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
