package com.ems.payroll.controller;

import com.ems.payroll.dto.PayrollRequest;
import com.ems.payroll.dto.PayrollResponse;
import com.ems.payroll.dto.PayrollSummaryResponse;
import com.ems.payroll.exception.ResourceNotFoundException;
import com.ems.payroll.service.PayrollService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link PayrollController} using {@link WebMvcTest}.
 */
@WebMvcTest(PayrollController.class)
class PayrollControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PayrollService payrollService;

    @Test
    void generatePayroll_returns201WithSummary() throws Exception {
        PayrollRequest request = PayrollRequest.builder()
                .employeeId(1L)
                .basicSalary(new BigDecimal("50000.00"))
                .bonus(new BigDecimal("5000.00"))
                .salaryMonth("2026-07")
                .build();

        PayrollSummaryResponse summary = PayrollSummaryResponse.builder()
                .employeeCode("EMP-001")
                .employeeName("Jane Doe")
                .salaryMonth("2026-07")
                .basicSalary(new BigDecimal("50000.00"))
                .allowances(new BigDecimal("15000.00"))
                .bonus(new BigDecimal("5000.00"))
                .tax(new BigDecimal("7000.00"))
                .netSalary(new BigDecimal("63000.00"))
                .build();

        when(payrollService.generatePayroll(any(PayrollRequest.class))).thenReturn(summary);

        mockMvc.perform(post("/payroll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeCode").value("EMP-001"))
                .andExpect(jsonPath("$.data.netSalary").value(63000.00));
    }

    @Test
    void generatePayroll_invalidRequestReturns400() throws Exception {
        // Missing basicSalary + bad month format
        PayrollRequest invalid = PayrollRequest.builder()
                .employeeId(1L)
                .salaryMonth("2026/07")
                .build();

        mockMvc.perform(post("/payroll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getPayrollById_returnsPayroll() throws Exception {
        PayrollResponse response = PayrollResponse.builder()
                .id(10L)
                .employeeId(1L)
                .employeeCode("EMP-001")
                .employeeName("Jane Doe")
                .basicSalary(new BigDecimal("50000.00"))
                .netSalary(new BigDecimal("63000.00"))
                .salaryMonth("2026-07")
                .build();

        when(payrollService.getPayrollById(eq(10L))).thenReturn(response);

        mockMvc.perform(get("/payroll/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.employeeName").value("Jane Doe"));
    }

    @Test
    void getPayrollById_notFoundReturns404() throws Exception {
        when(payrollService.getPayrollById(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Payroll not found with id=99"));

        mockMvc.perform(get("/payroll/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Payroll not found with id=99"));
    }
}
