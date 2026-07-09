package com.ems.department.controller;

import com.ems.department.dto.DepartmentRequest;
import com.ems.department.dto.DepartmentResponse;
import com.ems.department.exception.ResourceNotFoundException;
import com.ems.department.service.DepartmentService;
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
 * Web-layer tests for {@link DepartmentController} using {@link WebMvcTest}.
 */
@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DepartmentService departmentService;

    @Test
    void createDepartment_returns201() throws Exception {
        DepartmentRequest request = DepartmentRequest.builder()
                .departmentName("Engineering")
                .managerName("Jane Smith")
                .location("Building A")
                .description("Product engineering")
                .build();

        DepartmentResponse response = DepartmentResponse.builder()
                .id(1L)
                .departmentName("Engineering")
                .managerName("Jane Smith")
                .location("Building A")
                .description("Product engineering")
                .build();

        when(departmentService.createDepartment(any(DepartmentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.departmentName").value("Engineering"));
    }

    @Test
    void createDepartment_invalidRequest_returns400() throws Exception {
        // Missing required departmentName -> bean validation should fail
        DepartmentRequest request = DepartmentRequest.builder()
                .managerName("Jane Smith")
                .build();

        mockMvc.perform(post("/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getDepartmentById_returns200() throws Exception {
        DepartmentResponse response = DepartmentResponse.builder()
                .id(1L)
                .departmentName("Engineering")
                .build();

        when(departmentService.getDepartmentById(eq(1L))).thenReturn(response);

        mockMvc.perform(get("/departments/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.departmentName").value("Engineering"));
    }

    @Test
    void getDepartmentById_notFound_returns404() throws Exception {
        when(departmentService.getDepartmentById(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Department", "id", 99L));

        mockMvc.perform(get("/departments/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/departments/99"));
    }
}
