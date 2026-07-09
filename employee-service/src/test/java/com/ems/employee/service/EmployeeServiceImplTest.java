package com.ems.employee.service;

import com.ems.employee.client.DepartmentClient;
import com.ems.employee.dto.DepartmentDto;
import com.ems.employee.dto.EmployeeRequest;
import com.ems.employee.dto.EmployeeResponse;
import com.ems.employee.entity.Employee;
import com.ems.employee.entity.EmployeeStatus;
import com.ems.employee.exception.BusinessException;
import com.ems.employee.exception.ResourceNotFoundException;
import com.ems.employee.mapper.EmployeeMapper;
import com.ems.employee.repository.EmployeeRepository;
import com.ems.employee.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link EmployeeServiceImpl}. The Feign {@link DepartmentClient} is mocked.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    // Use the real mapper for realistic entity <-> dto translation.
    @org.mockito.Spy
    private EmployeeMapper employeeMapper = new EmployeeMapper();

    @Mock
    private DepartmentClient departmentClient;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private EmployeeRequest request;

    @BeforeEach
    void setUp() {
        request = EmployeeRequest.builder()
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada.lovelace@ems.com")
                .phone("+1-202-555-0143")
                .designation("Senior Software Engineer")
                .departmentId(1L)
                .build();
    }

    @Test
    void create_generatesEmployeeCode_andPersists() {
        when(employeeRepository.existsByEmail(request.getEmail())).thenReturn(false);
        // First save assigns the id; second save persists the generated code.
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee e = invocation.getArgument(0);
            if (e.getId() == null) {
                e.setId(42L);
            }
            return e;
        });

        EmployeeResponse response = employeeService.create(request);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository, org.mockito.Mockito.times(2)).save(captor.capture());

        assertThat(response.getEmployeeCode()).isNotBlank();
        assertThat(response.getEmployeeCode()).matches("EMP-\\d{4}-000042");
        assertThat(response.getStatus()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(response.getEmail()).isEqualTo("ada.lovelace@ems.com");
    }

    @Test
    void create_duplicateEmail_throwsBusinessException() {
        when(employeeRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already exists");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getById_enrichesWithDepartmentFromFeignClient() {
        Employee employee = Employee.builder()
                .id(42L)
                .employeeCode("EMP-2026-000042")
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada.lovelace@ems.com")
                .departmentId(1L)
                .status(EmployeeStatus.ACTIVE)
                .build();
        when(employeeRepository.findById(42L)).thenReturn(Optional.of(employee));
        when(departmentClient.getDepartmentById(1L)).thenReturn(com.ems.employee.dto.ApiResponse.success(
                "ok",
                DepartmentDto.builder()
                        .id(1L)
                        .departmentName("Engineering")
                        .managerName("Grace Hopper")
                        .location("Building A")
                        .build()));

        EmployeeResponse response = employeeService.getById(42L);

        assertThat(response.getDepartment()).isNotNull();
        assertThat(response.getDepartment().getDepartmentName()).isEqualTo("Engineering");
        verify(departmentClient).getDepartmentById(1L);
    }

    @Test
    void getById_notFound_throwsResourceNotFoundException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Employee");

        verify(departmentClient, never()).getDepartmentById(anyLong());
    }

    @Test
    void search_returnsMappedPage() {
        Employee employee = Employee.builder()
                .id(1L)
                .employeeCode("EMP-2026-000001")
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada.lovelace@ems.com")
                .status(EmployeeStatus.ACTIVE)
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> page = new PageImpl<>(List.of(employee), pageable, 1);
        when(employeeRepository.search("lovelace", pageable)).thenReturn(page);

        Page<EmployeeResponse> result = employeeService.search("lovelace", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("ada.lovelace@ems.com");
    }

    @Test
    void delete_missingEmployee_throwsResourceNotFoundException() {
        when(employeeRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> employeeService.delete(5L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(employeeRepository, never()).deleteById(anyLong());
    }
}
