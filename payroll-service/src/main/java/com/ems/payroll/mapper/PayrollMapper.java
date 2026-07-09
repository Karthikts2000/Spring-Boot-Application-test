package com.ems.payroll.mapper;

import com.ems.payroll.dto.EmployeeDto;
import com.ems.payroll.dto.PayrollResponse;
import com.ems.payroll.dto.PayrollSummaryResponse;
import com.ems.payroll.entity.Payroll;
import org.springframework.stereotype.Component;

/**
 * Plain mapper converting between {@link Payroll} entities and DTOs, optionally
 * enriching with {@link EmployeeDto} data from employee-service.
 */
@Component
public class PayrollMapper {

    /** Maps a payroll entity plus employee context to the full response DTO. */
    public PayrollResponse toResponse(Payroll payroll, EmployeeDto employee) {
        PayrollResponse.PayrollResponseBuilder builder = PayrollResponse.builder()
                .id(payroll.getId())
                .employeeId(payroll.getEmployeeId())
                .basicSalary(payroll.getBasicSalary())
                .allowances(payroll.getAllowances())
                .bonus(payroll.getBonus())
                .tax(payroll.getTax())
                .netSalary(payroll.getNetSalary())
                .salaryMonth(payroll.getSalaryMonth())
                .createdAt(payroll.getCreatedAt())
                .updatedAt(payroll.getUpdatedAt());

        if (employee != null) {
            builder.employeeCode(employee.getEmployeeCode())
                    .employeeName(employee.fullName())
                    .designation(employee.getDesignation());
        }
        return builder.build();
    }

    /** Maps a payroll entity plus employee context to the compact summary DTO. */
    public PayrollSummaryResponse toSummary(Payroll payroll, EmployeeDto employee) {
        PayrollSummaryResponse.PayrollSummaryResponseBuilder builder = PayrollSummaryResponse.builder()
                .salaryMonth(payroll.getSalaryMonth())
                .basicSalary(payroll.getBasicSalary())
                .allowances(payroll.getAllowances())
                .bonus(payroll.getBonus())
                .tax(payroll.getTax())
                .netSalary(payroll.getNetSalary());

        if (employee != null) {
            builder.employeeCode(employee.getEmployeeCode())
                    .employeeName(employee.fullName());
        }
        return builder.build();
    }
}
