package com.ems.payroll.service.impl;

import com.ems.payroll.client.EmployeeClient;
import com.ems.payroll.config.PayrollProperties;
import com.ems.payroll.dto.EmployeeDto;
import com.ems.payroll.dto.PayrollRequest;
import com.ems.payroll.dto.PayrollResponse;
import com.ems.payroll.dto.PayrollSummaryResponse;
import com.ems.payroll.entity.Payroll;
import com.ems.payroll.exception.BusinessException;
import com.ems.payroll.exception.ResourceNotFoundException;
import com.ems.payroll.exception.ValidationException;
import com.ems.payroll.mapper.PayrollMapper;
import com.ems.payroll.repository.PayrollRepository;
import com.ems.payroll.service.PayrollService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Default implementation of {@link PayrollService}.
 *
 * <p>Salary calculation (all amounts scaled to 2 dp, HALF_UP):
 * <ul>
 *   <li>HRA = basic * hraRate</li>
 *   <li>other allowance = basic * otherAllowanceRate</li>
 *   <li>allowances = HRA + other allowance</li>
 *   <li>gross = basic + allowances + bonus</li>
 *   <li>tax = gross * taxRate</li>
 *   <li>net = gross - tax</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    /** Standard money scale used across all monetary computations. */
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final PayrollRepository payrollRepository;
    private final EmployeeClient employeeClient;
    private final PayrollMapper payrollMapper;
    private final PayrollProperties properties;

    @Override
    @Transactional
    public PayrollSummaryResponse generatePayroll(PayrollRequest request) {
        log.info("Generating payroll for employeeId={} month={}", request.getEmployeeId(), request.getSalaryMonth());

        // 1. Validate the employee exists via employee-service (Feign).
        EmployeeDto employee = fetchAndValidateEmployee(request.getEmployeeId());

        // 2. Reject duplicate payroll for the same employee/month.
        if (payrollRepository.existsByEmployeeIdAndSalaryMonth(request.getEmployeeId(), request.getSalaryMonth())) {
            throw new BusinessException("Payroll already exists for employeeId="
                    + request.getEmployeeId() + " and month=" + request.getSalaryMonth());
        }

        // 3. Compute salary and persist.
        Payroll payroll = buildPayrollFromRequest(new Payroll(), request);
        Payroll saved = payrollRepository.save(payroll);
        log.info("Payroll generated id={} netSalary={}", saved.getId(), saved.getNetSalary());

        return payrollMapper.toSummary(saved, employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollResponse> getPayrollHistory(Long employeeId) {
        // Enrich once; all records share the same employee.
        EmployeeDto employee = safeFetchEmployee(employeeId);
        return payrollRepository.findByEmployeeIdOrderBySalaryMonthDesc(employeeId).stream()
                .map(p -> payrollMapper.toResponse(p, employee))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PayrollResponse> getPayrollHistory(Long employeeId, Pageable pageable) {
        EmployeeDto employee = safeFetchEmployee(employeeId);
        return payrollRepository.findByEmployeeId(employeeId, pageable)
                .map(p -> payrollMapper.toResponse(p, employee));
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollResponse getPayrollById(Long id) {
        Payroll payroll = findByIdOrThrow(id);
        EmployeeDto employee = safeFetchEmployee(payroll.getEmployeeId());
        return payrollMapper.toResponse(payroll, employee);
    }

    @Override
    @Transactional
    public PayrollResponse updatePayroll(Long id, PayrollRequest request) {
        log.info("Updating payroll id={}", id);
        Payroll payroll = findByIdOrThrow(id);

        // Validate the (possibly changed) employee.
        EmployeeDto employee = fetchAndValidateEmployee(request.getEmployeeId());

        // If employee/month combination changed, ensure it doesn't collide with another record.
        boolean keyChanged = !payroll.getEmployeeId().equals(request.getEmployeeId())
                || !payroll.getSalaryMonth().equals(request.getSalaryMonth());
        if (keyChanged
                && payrollRepository.existsByEmployeeIdAndSalaryMonth(request.getEmployeeId(), request.getSalaryMonth())) {
            throw new BusinessException("Another payroll already exists for employeeId="
                    + request.getEmployeeId() + " and month=" + request.getSalaryMonth());
        }

        buildPayrollFromRequest(payroll, request);
        Payroll saved = payrollRepository.save(payroll);
        log.info("Payroll updated id={} netSalary={}", saved.getId(), saved.getNetSalary());
        return payrollMapper.toResponse(saved, employee);
    }

    @Override
    @Transactional
    public void deletePayroll(Long id) {
        Payroll payroll = findByIdOrThrow(id);
        payrollRepository.delete(payroll);
        log.info("Payroll deleted id={}", id);
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /**
     * Computes the salary breakdown from the request and populates the given entity.
     * Reused by both create and update paths.
     */
    private Payroll buildPayrollFromRequest(Payroll payroll, PayrollRequest request) {
        BigDecimal basic = scale(request.getBasicSalary());
        if (basic.signum() <= 0) {
            throw new ValidationException("basicSalary must be greater than zero");
        }

        BigDecimal bonus = request.getBonus() != null
                ? scale(request.getBonus())
                : scale(properties.getDefaultBonus());

        BigDecimal hra = scale(basic.multiply(properties.getHraRate()));
        BigDecimal otherAllowance = scale(basic.multiply(properties.getOtherAllowanceRate()));
        BigDecimal allowances = scale(hra.add(otherAllowance));

        BigDecimal gross = scale(basic.add(allowances).add(bonus));
        BigDecimal tax = scale(gross.multiply(properties.getTaxRate()));
        BigDecimal net = scale(gross.subtract(tax));

        payroll.setEmployeeId(request.getEmployeeId());
        payroll.setSalaryMonth(request.getSalaryMonth());
        payroll.setBasicSalary(basic);
        payroll.setAllowances(allowances);
        payroll.setBonus(bonus);
        payroll.setTax(tax);
        payroll.setNetSalary(net);
        return payroll;
    }

    /** Scales a monetary value to 2 dp using HALF_UP. */
    private BigDecimal scale(BigDecimal value) {
        return value.setScale(MONEY_SCALE, ROUNDING);
    }

    private Payroll findByIdOrThrow(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll not found with id=" + id));
    }

    /** Validates the employee exists; throws if unresolved (fallback returns null id). */
    private EmployeeDto fetchAndValidateEmployee(Long employeeId) {
        // employee-service wraps its payload in an ApiResponse envelope; unwrap the data.
        var response = employeeClient.getEmployeeById(employeeId);
        EmployeeDto employee = response != null ? response.getData() : null;
        if (employee == null || employee.getId() == null) {
            throw new ResourceNotFoundException("Employee not found or employee-service unavailable for id=" + employeeId);
        }
        return employee;
    }

    /** Fetches an employee for enrichment only; tolerates fallback placeholders. */
    private EmployeeDto safeFetchEmployee(Long employeeId) {
        try {
            var response = employeeClient.getEmployeeById(employeeId);
            return response != null ? response.getData() : null;
        } catch (Exception ex) {
            log.warn("Unable to enrich employee id={}: {}", employeeId, ex.getMessage());
            return null;
        }
    }
}
