package com.ems.department.service;

import com.ems.department.dto.DepartmentRequest;
import com.ems.department.dto.DepartmentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Business operations for managing departments.
 */
public interface DepartmentService {

    /**
     * Create a new department.
     *
     * @param request the department data
     * @return the created department
     */
    DepartmentResponse createDepartment(DepartmentRequest request);

    /**
     * Retrieve a page of departments.
     *
     * @param pageable pagination and sorting information
     * @return a page of departments
     */
    Page<DepartmentResponse> getAllDepartments(Pageable pageable);

    /**
     * Retrieve a single department by id.
     *
     * @param id the department id
     * @return the department
     */
    DepartmentResponse getDepartmentById(Long id);

    /**
     * Update an existing department.
     *
     * @param id      the department id
     * @param request the new department data
     * @return the updated department
     */
    DepartmentResponse updateDepartment(Long id, DepartmentRequest request);

    /**
     * Delete a department by id.
     *
     * @param id the department id
     */
    void deleteDepartment(Long id);
}
