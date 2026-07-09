package com.ems.employee.service.impl;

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
import com.ems.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

/**
 * Default {@link EmployeeService} implementation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final DepartmentClient departmentClient;

    @Override
    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        log.info("Creating employee with email {}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("An employee already exists with email: " + request.getEmail());
        }

        Employee employee = employeeMapper.toEntity(request);
        if (employee.getStatus() == null) {
            employee.setStatus(EmployeeStatus.ACTIVE);
        }

        // employee_code is NOT NULL + UNIQUE, but the final code embeds the generated id.
        // Use a unique temporary placeholder for the initial insert, then derive the stable
        // code once the id is known and update it (all within this transaction).
        employee.setEmployeeCode("TMP-" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        Employee saved = employeeRepository.save(employee);
        saved.setEmployeeCode(generateEmployeeCode(saved.getId()));
        saved = employeeRepository.save(saved);

        log.info("Created employee id={} code={}", saved.getId(), saved.getEmployeeCode());
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        EmployeeResponse response = employeeMapper.toResponse(employee);
        response.setDepartment(resolveDepartment(employee.getDepartmentId()));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAll(Pageable pageable) {
        return employeeRepository.findAll(pageable).map(employeeMapper::toResponse);
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        log.info("Updating employee id={}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        // Guard against assigning an email already used by a different employee.
        if (employeeRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new BusinessException("Another employee already exists with email: " + request.getEmail());
        }

        employeeMapper.updateEntity(employee, request);
        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee", "id", id);
        }
        employeeRepository.deleteById(id);
        log.info("Deleted employee id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(String keyword, Pageable pageable) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        return employeeRepository.search(safeKeyword, pageable).map(employeeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getByDepartment(Long departmentId, Pageable pageable) {
        return employeeRepository.findByDepartmentId(departmentId, pageable).map(employeeMapper::toResponse);
    }

    /**
     * Resolve department details via Feign. The client's fallback guarantees a non-null
     * placeholder if department-service is unavailable, so this never breaks employee reads.
     */
    private DepartmentDto resolveDepartment(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        try {
            // department-service wraps its payload in an ApiResponse envelope; unwrap the data.
            var response = departmentClient.getDepartmentById(departmentId);
            return response != null ? response.getData() : null;
        } catch (Exception ex) {
            // Defensive: even if the circuit breaker/fallback is bypassed, degrade gracefully.
            log.warn("Could not enrich department id={}: {}", departmentId, ex.getMessage());
            return DepartmentDto.builder()
                    .id(departmentId)
                    .departmentName("Unknown/Unavailable")
                    .managerName("N/A")
                    .location("N/A")
                    .build();
        }
    }

    /** Produce a stable, zero-padded code such as {@code EMP-2026-000042}. */
    private String generateEmployeeCode(Long id) {
        return String.format("EMP-%d-%06d", Year.now().getValue(), id);
    }
}
