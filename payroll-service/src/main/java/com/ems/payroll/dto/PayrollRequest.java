package com.ems.payroll.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Payload for generating or updating a payroll record.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to generate or update payroll for an employee for a given month")
public class PayrollRequest {

    @NotNull(message = "employeeId is required")
    @Schema(description = "Identifier of the employee", example = "1")
    private Long employeeId;

    @NotNull(message = "basicSalary is required")
    @Positive(message = "basicSalary must be greater than zero")
    @Schema(description = "Basic salary for the month", example = "50000.00")
    private BigDecimal basicSalary;

    @PositiveOrZero(message = "bonus cannot be negative")
    @Schema(description = "Optional bonus; defaults to configured value when omitted", example = "5000.00")
    private BigDecimal bonus;

    @NotBlank(message = "salaryMonth is required")
    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "salaryMonth must be in yyyy-MM format")
    @Schema(description = "Salary month in yyyy-MM format", example = "2026-07")
    private String salaryMonth;
}
