package com.ems.employee.controller;

import com.ems.employee.dto.DepartmentDto;
import com.ems.employee.dto.EmployeeRequest;
import com.ems.employee.dto.EmployeeResponse;
import com.ems.employee.entity.EmployeeStatus;
import com.ems.employee.exception.ResourceNotFoundException;
import com.ems.employee.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link EmployeeController} with the service mocked.
 */
@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void create_returns201AndBody() throws Exception {
        EmployeeRequest request = EmployeeRequest.builder()
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada.lovelace@ems.com")
                .departmentId(1L)
                .build();

        EmployeeResponse response = EmployeeResponse.builder()
                .id(42L)
                .employeeCode("EMP-2026-000042")
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada.lovelace@ems.com")
                .departmentId(1L)
                .status(EmployeeStatus.ACTIVE)
                .build();

        when(employeeService.create(any(EmployeeRequest.class))).thenReturn(response);

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeCode").value("EMP-2026-000042"))
                .andExpect(jsonPath("$.data.email").value("ada.lovelace@ems.com"));
    }

    @Test
    void create_invalidRequest_returns400() throws Exception {
        // Missing required firstName / email / departmentId
        EmployeeRequest invalid = EmployeeRequest.builder().lastName("Lovelace").build();

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    void getById_returnsEnrichedEmployee() throws Exception {
        EmployeeResponse response = EmployeeResponse.builder()
                .id(42L)
                .employeeCode("EMP-2026-000042")
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada.lovelace@ems.com")
                .departmentId(1L)
                .status(EmployeeStatus.ACTIVE)
                .department(DepartmentDto.builder().id(1L).departmentName("Engineering").build())
                .build();

        when(employeeService.getById(eq(42L))).thenReturn(response);

        mockMvc.perform(get("/employees/{id}", 42L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(42))
                .andExpect(jsonPath("$.data.department.departmentName").value("Engineering"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(employeeService.getById(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Employee", "id", 99L));

        mockMvc.perform(get("/employees/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/employees/99"));
    }
}
