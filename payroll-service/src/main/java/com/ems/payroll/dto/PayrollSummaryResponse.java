package com.ems.payroll.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Compact payroll summary returned when a payroll is generated, combining the
 * computed salary breakdown with key employee identifiers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Summary of a generated payroll with employee context")
public class PayrollSummaryResponse {

    @Schema(example = "EMP-001")
    private String employeeCode;

    @Schema(example = "Jane Doe")
    private String employeeName;

    @Schema(example = "2026-07")
    private String salaryMonth;

    @Schema(example = "50000.00")
    private BigDecimal basicSalary;

    /** Total allowances (HRA + other). */
    @Schema(example = "15000.00")
    private BigDecimal allowances;

    @Schema(example = "5000.00")
    private BigDecimal bonus;

    @Schema(example = "7000.00")
    private BigDecimal tax;

    @Schema(example = "63000.00")
    private BigDecimal netSalary;
}
