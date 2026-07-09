package com.ems.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Projection of department-service's {@code DepartmentResponse}, consumed via Feign
 * and embedded inside {@link EmployeeResponse}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Department details resolved from department-service")
public class DepartmentDto {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "Engineering")
    private String departmentName;

    @Schema(example = "Grace Hopper")
    private String managerName;

    @Schema(example = "Building A, Floor 3")
    private String location;
}
