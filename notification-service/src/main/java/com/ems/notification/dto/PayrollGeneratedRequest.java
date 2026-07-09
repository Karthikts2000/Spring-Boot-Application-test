package com.ems.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Request body for the payroll-generated event endpoint.
 */
@Schema(description = "Payload published by payroll-service when a payslip is generated")
public record PayrollGeneratedRequest(

        @Schema(example = "9001")
        @NotNull(message = "payrollId is required")
        Long payrollId,

        @Schema(example = "101")
        @NotNull(message = "employeeId is required")
        Long employeeId,

        @Schema(example = "jane.doe@ems.com")
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @Schema(example = "2026-06")
        @NotBlank(message = "salaryMonth is required")
        String salaryMonth,

        @Schema(example = "7500.00")
        @NotNull(message = "netSalary is required")
        @PositiveOrZero(message = "netSalary must be zero or positive")
        BigDecimal netSalary
) {
}
