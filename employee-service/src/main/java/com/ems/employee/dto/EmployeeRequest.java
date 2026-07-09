package com.ems.employee.dto;

import com.ems.employee.entity.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Inbound payload used to create or update an employee.
 *
 * <p>Note: {@code employeeCode} is intentionally absent — it is generated server-side.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payload for creating or updating an employee")
public class EmployeeRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Schema(example = "Ada", requiredMode = Schema.RequiredMode.REQUIRED)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    @Schema(example = "Lovelace", requiredMode = Schema.RequiredMode.REQUIRED)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Schema(example = "ada.lovelace@ems.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Pattern(regexp = "^$|^\\+?[0-9\\-\\s]{7,20}$", message = "Phone must be a valid phone number")
    @Schema(example = "+1-202-555-0143")
    private String phone;

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    @Schema(example = "Senior Software Engineer")
    private String designation;

    @NotNull(message = "Department id is required")
    @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long departmentId;

    /** Optional; defaults to ACTIVE when omitted on create. */
    @Schema(example = "ACTIVE", description = "Employee status; defaults to ACTIVE if omitted")
    private EmployeeStatus status;
}
