package com.ems.payroll.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Full payroll representation returned by read/update endpoints, enriched with
 * employee information fetched from the employee-service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Full payroll record including employee details")
public class PayrollResponse {

    private Long id;
    private Long employeeId;
    private String employeeCode;
    private String employeeName;
    private String designation;

    private BigDecimal basicSalary;
    private BigDecimal allowances;
    private BigDecimal bonus;
    private BigDecimal tax;
    private BigDecimal netSalary;
    private String salaryMonth;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
