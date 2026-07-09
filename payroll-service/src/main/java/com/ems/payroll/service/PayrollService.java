package com.ems.payroll.service;

import com.ems.payroll.dto.PayrollRequest;
import com.ems.payroll.dto.PayrollResponse;
import com.ems.payroll.dto.PayrollSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Business operations for payroll generation and management.
 */
public interface PayrollService {

    /** Generates a payroll for an employee/month after validating and computing salary. */
    PayrollSummaryResponse generatePayroll(PayrollRequest request);

    /** Returns full payroll history for an employee. */
    List<PayrollResponse> getPayrollHistory(Long employeeId);

    /** Returns paginated payroll history for an employee. */
    Page<PayrollResponse> getPayrollHistory(Long employeeId, Pageable pageable);

    /** Returns a single payroll by id or throws if not found. */
    PayrollResponse getPayrollById(Long id);

    /** Updates and recomputes an existing payroll. */
    PayrollResponse updatePayroll(Long id, PayrollRequest request);

    /** Deletes a payroll by id or throws if not found. */
    void deletePayroll(Long id);
}
