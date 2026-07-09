package com.ems.employee.service;

import com.ems.employee.dto.EmployeeRequest;
import com.ems.employee.dto.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Business operations for managing employees.
 */
public interface EmployeeService {

    /** Create a new employee, generating a unique employee code. */
    EmployeeResponse create(EmployeeRequest request);

    /** Retrieve a single employee enriched with its department details. */
    EmployeeResponse getById(Long id);

    /** List all employees (paged / sorted). */
    Page<EmployeeResponse> getAll(Pageable pageable);

    /** Update an existing employee. */
    EmployeeResponse update(Long id, EmployeeRequest request);

    /** Delete an employee by id. */
    void delete(Long id);

    /** Free-text search across name, email, code and designation. */
    Page<EmployeeResponse> search(String keyword, Pageable pageable);

    /** List employees belonging to a given department. */
    Page<EmployeeResponse> getByDepartment(Long departmentId, Pageable pageable);
}
