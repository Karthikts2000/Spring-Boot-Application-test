package com.ems.payroll.service;

import com.ems.payroll.client.EmployeeClient;
import com.ems.payroll.config.PayrollProperties;
import com.ems.payroll.dto.ApiResponse;
import com.ems.payroll.dto.EmployeeDto;
import com.ems.payroll.dto.PayrollRequest;
import com.ems.payroll.dto.PayrollSummaryResponse;
import com.ems.payroll.entity.Payroll;
import com.ems.payroll.exception.BusinessException;
import com.ems.payroll.exception.ResourceNotFoundException;
import com.ems.payroll.mapper.PayrollMapper;
import com.ems.payroll.repository.PayrollRepository;
import com.ems.payroll.service.impl.PayrollServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PayrollServiceImpl}, focusing on BigDecimal salary math,
 * duplicate detection, employee enrichment, and not-found handling.
 */
@ExtendWith(MockitoExtension.class)
class PayrollServiceImplTest {

    @Mock
    private PayrollRepository payrollRepository;
    @Mock
    private EmployeeClient employeeClient;

    // Use a real mapper so summary enrichment is exercised end-to-end.
    private final PayrollMapper payrollMapper = new PayrollMapper();

    private PayrollProperties properties;

    @InjectMocks
    private PayrollServiceImpl payrollService;

    private EmployeeDto employee;

    @BeforeEach
    void setUp() {
        properties = new PayrollProperties();
        properties.setHraRate(new BigDecimal("0.20"));
        properties.setOtherAllowanceRate(new BigDecimal("0.10"));
        properties.setTaxRate(new BigDecimal("0.10"));
        properties.setDefaultBonus(BigDecimal.ZERO);

        // Re-create the service with the real mapper + configured properties.
        payrollService = new PayrollServiceImpl(payrollRepository, employeeClient, payrollMapper, properties);

        employee = EmployeeDto.builder()
                .id(1L)
                .employeeCode("EMP-001")
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@ems.com")
                .designation("Engineer")
                .build();
    }

    private PayrollRequest sampleRequest() {
        return PayrollRequest.builder()
                .employeeId(1L)
                .basicSalary(new BigDecimal("50000.00"))
                .bonus(new BigDecimal("5000.00"))
                .salaryMonth("2026-07")
                .build();
    }

    @Test
    @DisplayName("generatePayroll computes salary breakdown correctly with BigDecimal precision")
    void generatePayroll_computesNetSalaryCorrectly() {
        when(employeeClient.getEmployeeById(1L)).thenReturn(ApiResponse.success("ok", employee));
        when(payrollRepository.existsByEmployeeIdAndSalaryMonth(1L, "2026-07")).thenReturn(false);
        // Return the entity that was passed to save (with computed values).
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(inv -> inv.getArgument(0));

        PayrollSummaryResponse summary = payrollService.generatePayroll(sampleRequest());

        // basic=50000; HRA=20%=10000; other=10%=5000; allowances=15000
        // gross=50000+15000+5000=70000; tax=10%=7000; net=63000
        assertThat(summary.getBasicSalary()).isEqualByComparingTo("50000.00");
        assertThat(summary.getAllowances()).isEqualByComparingTo("15000.00");
        assertThat(summary.getBonus()).isEqualByComparingTo("5000.00");
        assertThat(summary.getTax()).isEqualByComparingTo("7000.00");
        assertThat(summary.getNetSalary()).isEqualByComparingTo("63000.00");

        // Enrichment from mocked EmployeeClient
        assertThat(summary.getEmployeeCode()).isEqualTo("EMP-001");
        assertThat(summary.getEmployeeName()).isEqualTo("Jane Doe");
        assertThat(summary.getSalaryMonth()).isEqualTo("2026-07");

        // Verify persisted amounts have scale 2
        ArgumentCaptor<Payroll> captor = ArgumentCaptor.forClass(Payroll.class);
        verify(payrollRepository).save(captor.capture());
        assertThat(captor.getValue().getNetSalary().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("generatePayroll defaults bonus to configured value when omitted")
    void generatePayroll_defaultsBonus() {
        when(employeeClient.getEmployeeById(1L)).thenReturn(ApiResponse.success("ok", employee));
        when(payrollRepository.existsByEmployeeIdAndSalaryMonth(anyLong(), anyString())).thenReturn(false);
        when(payrollRepository.save(any(Payroll.class))).thenAnswer(inv -> inv.getArgument(0));

        PayrollRequest request = sampleRequest();
        request.setBonus(null);

        PayrollSummaryResponse summary = payrollService.generatePayroll(request);

        // bonus=0; gross=50000+15000=65000; tax=6500; net=58500
        assertThat(summary.getBonus()).isEqualByComparingTo("0.00");
        assertThat(summary.getTax()).isEqualByComparingTo("6500.00");
        assertThat(summary.getNetSalary()).isEqualByComparingTo("58500.00");
    }

    @Test
    @DisplayName("generatePayroll throws BusinessException on duplicate employee/month")
    void generatePayroll_duplicateThrows() {
        when(employeeClient.getEmployeeById(1L)).thenReturn(ApiResponse.success("ok", employee));
        when(payrollRepository.existsByEmployeeIdAndSalaryMonth(1L, "2026-07")).thenReturn(true);

        assertThatThrownBy(() -> payrollService.generatePayroll(sampleRequest()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");

        verify(payrollRepository, never()).save(any());
    }

    @Test
    @DisplayName("generatePayroll throws ResourceNotFoundException when employee unresolved")
    void generatePayroll_employeeNotFound() {
        // Fallback-style placeholder with null id => treated as not found.
        when(employeeClient.getEmployeeById(1L))
                .thenReturn(ApiResponse.success("fallback", EmployeeDto.builder().id(null).build()));

        assertThatThrownBy(() -> payrollService.generatePayroll(sampleRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Employee not found");

        verify(payrollRepository, never()).save(any());
    }

    @Test
    @DisplayName("getPayrollById throws ResourceNotFoundException when missing")
    void getPayrollById_notFound() {
        when(payrollRepository.findById(99L)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> payrollService.getPayrollById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Payroll not found");
    }
}
