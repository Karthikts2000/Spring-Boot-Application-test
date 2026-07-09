package com.ems.employee.dto;

import com.ems.employee.entity.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Outbound representation of an employee. When resolved for a single-record lookup,
 * {@link #department} is enriched with data fetched from department-service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Employee resource returned to clients")
public class EmployeeResponse {

    @Schema(example = "42")
    private Long id;

    @Schema(example = "EMP-2026-000042")
    private String employeeCode;

    @Schema(example = "Ada")
    private String firstName;

    @Schema(example = "Lovelace")
    private String lastName;

    @Schema(example = "ada.lovelace@ems.com")
    private String email;

    @Schema(example = "+1-202-555-0143")
    private String phone;

    @Schema(example = "Senior Software Engineer")
    private String designation;

    @Schema(example = "1")
    private Long departmentId;

    @Schema(example = "ACTIVE")
    private EmployeeStatus status;

    /** Populated via Feign for single-employee lookups; may be null on list views. */
    @Schema(description = "Department details resolved from department-service")
    private DepartmentDto department;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
