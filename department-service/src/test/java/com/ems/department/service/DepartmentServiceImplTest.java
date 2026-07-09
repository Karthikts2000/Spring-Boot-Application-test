package com.ems.department.service;

import com.ems.department.dto.DepartmentRequest;
import com.ems.department.dto.DepartmentResponse;
import com.ems.department.entity.Department;
import com.ems.department.exception.BusinessException;
import com.ems.department.exception.ResourceNotFoundException;
import com.ems.department.mapper.DepartmentMapper;
import com.ems.department.repository.DepartmentRepository;
import com.ems.department.service.impl.DepartmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link DepartmentServiceImpl} using JUnit 5 + Mockito.
 */
@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {

    @Mock
    private DepartmentRepository departmentRepository;

    // Use the real mapper (plain class) to exercise mapping logic
    @org.mockito.Spy
    private DepartmentMapper departmentMapper = new DepartmentMapper();

    @InjectMocks
    private DepartmentServiceImpl departmentService;

    private DepartmentRequest request;
    private Department entity;

    @BeforeEach
    void setUp() {
        request = DepartmentRequest.builder()
                .departmentName("Engineering")
                .managerName("Jane Smith")
                .location("Building A")
                .description("Product engineering")
                .build();

        entity = Department.builder()
                .id(1L)
                .departmentName("Engineering")
                .managerName("Jane Smith")
                .location("Building A")
                .description("Product engineering")
                .build();
    }

    @Test
    @DisplayName("createDepartment persists and returns the new department")
    void createDepartment_success() {
        when(departmentRepository.existsByDepartmentName("Engineering")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenReturn(entity);

        DepartmentResponse result = departmentService.createDepartment(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDepartmentName()).isEqualTo("Engineering");
        verify(departmentRepository).save(any(Department.class));
    }

    @Test
    @DisplayName("createDepartment throws BusinessException on duplicate name")
    void createDepartment_duplicate_throws() {
        when(departmentRepository.existsByDepartmentName("Engineering")).thenReturn(true);

        assertThatThrownBy(() -> departmentService.createDepartment(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Engineering");

        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    @DisplayName("getDepartmentById returns the department when it exists")
    void getDepartmentById_success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(entity));

        DepartmentResponse result = departmentService.getDepartmentById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getDepartmentName()).isEqualTo("Engineering");
    }

    @Test
    @DisplayName("getDepartmentById throws ResourceNotFoundException when missing")
    void getDepartmentById_notFound_throws() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.getDepartmentById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateDepartment updates fields and returns the result")
    void updateDepartment_success() {
        DepartmentRequest updateReq = DepartmentRequest.builder()
                .departmentName("Engineering")
                .managerName("John Doe")
                .location("Building B")
                .description("Updated")
                .build();

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(departmentRepository.save(any(Department.class))).thenReturn(entity);

        DepartmentResponse result = departmentService.updateDepartment(1L, updateReq);

        assertThat(result).isNotNull();
        assertThat(entity.getManagerName()).isEqualTo("John Doe");
        assertThat(entity.getLocation()).isEqualTo("Building B");
        verify(departmentRepository).save(entity);
    }

    @Test
    @DisplayName("deleteDepartment removes an existing department")
    void deleteDepartment_success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(entity));

        departmentService.deleteDepartment(1L);

        verify(departmentRepository, times(1)).delete(entity);
    }

    @Test
    @DisplayName("deleteDepartment throws when the department does not exist")
    void deleteDepartment_notFound_throws() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.deleteDepartment(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(departmentRepository, never()).delete(any(Department.class));
    }
}
