package com.ems.department.mapper;

import com.ems.department.dto.DepartmentRequest;
import com.ems.department.dto.DepartmentResponse;
import com.ems.department.entity.Department;
import org.springframework.stereotype.Component;

/**
 * Plain mapper converting between {@link Department} entities and their DTOs.
 */
@Component
public class DepartmentMapper {

    /**
     * Build a new {@link Department} entity from a request payload.
     *
     * @param request the inbound request
     * @return a new (unpersisted) entity
     */
    public Department toEntity(DepartmentRequest request) {
        if (request == null) {
            return null;
        }
        return Department.builder()
                .departmentName(request.getDepartmentName())
                .managerName(request.getManagerName())
                .location(request.getLocation())
                .description(request.getDescription())
                .build();
    }

    /**
     * Copy mutable fields from a request onto an existing entity (for updates).
     *
     * @param entity  the target entity (managed)
     * @param request the inbound request
     */
    public void updateEntity(Department entity, DepartmentRequest request) {
        if (entity == null || request == null) {
            return;
        }
        entity.setDepartmentName(request.getDepartmentName());
        entity.setManagerName(request.getManagerName());
        entity.setLocation(request.getLocation());
        entity.setDescription(request.getDescription());
    }

    /**
     * Convert an entity to its response representation.
     *
     * @param entity the source entity
     * @return the response DTO
     */
    public DepartmentResponse toResponse(Department entity) {
        if (entity == null) {
            return null;
        }
        return DepartmentResponse.builder()
                .id(entity.getId())
                .departmentName(entity.getDepartmentName())
                .managerName(entity.getManagerName())
                .location(entity.getLocation())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
