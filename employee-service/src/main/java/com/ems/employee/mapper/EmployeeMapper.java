package com.ems.employee.mapper;

import com.ems.employee.dto.EmployeeRequest;
import com.ems.employee.dto.EmployeeResponse;
import com.ems.employee.entity.Employee;
import org.springframework.stereotype.Component;

/**
 * Plain (hand-written) mapper between {@link Employee} entities and their DTOs.
 */
@Component
public class EmployeeMapper {

    /**
     * Build a new entity from a create request. {@code employeeCode}, timestamps and
     * default status are assigned by the service / entity lifecycle callbacks.
     */
    public Employee toEntity(EmployeeRequest request) {
        return Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .designation(request.getDesignation())
                .departmentId(request.getDepartmentId())
                .status(request.getStatus())
                .build();
    }

    /**
     * Copy mutable fields from an update request onto an existing entity.
     * Neither {@code employeeCode} nor {@code id} are ever changed here.
     */
    public void updateEntity(Employee entity, EmployeeRequest request) {
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        entity.setDesignation(request.getDesignation());
        entity.setDepartmentId(request.getDepartmentId());
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }
    }

    /** Map an entity to a response, without department enrichment. */
    public EmployeeResponse toResponse(Employee entity) {
        return EmployeeResponse.builder()
                .id(entity.getId())
                .employeeCode(entity.getEmployeeCode())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .designation(entity.getDesignation())
                .departmentId(entity.getDepartmentId())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
