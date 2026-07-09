package com.ems.department.service.impl;

import com.ems.department.dto.DepartmentRequest;
import com.ems.department.dto.DepartmentResponse;
import com.ems.department.entity.Department;
import com.ems.department.exception.BusinessException;
import com.ems.department.exception.ResourceNotFoundException;
import com.ems.department.mapper.DepartmentMapper;
import com.ems.department.repository.DepartmentRepository;
import com.ems.department.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link DepartmentService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        log.debug("Creating department with name '{}'", request.getDepartmentName());

        // Reject duplicate department names
        if (departmentRepository.existsByDepartmentName(request.getDepartmentName())) {
            throw new BusinessException(
                    "Department already exists with name: " + request.getDepartmentName());
        }

        Department entity = departmentMapper.toEntity(request);
        Department saved = departmentRepository.save(entity);

        log.info("Created department id={} name='{}'", saved.getId(), saved.getDepartmentName());
        return departmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentResponse> getAllDepartments(Pageable pageable) {
        log.debug("Fetching departments page={} size={}",
                pageable.getPageNumber(), pageable.getPageSize());
        return departmentRepository.findAll(pageable)
                .map(departmentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        log.debug("Fetching department id={}", id);
        Department entity = findByIdOrThrow(id);
        return departmentMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        log.debug("Updating department id={}", id);
        Department entity = findByIdOrThrow(id);

        // If the name is changing, ensure the new name is not already taken
        if (!entity.getDepartmentName().equals(request.getDepartmentName())
                && departmentRepository.existsByDepartmentName(request.getDepartmentName())) {
            throw new BusinessException(
                    "Department already exists with name: " + request.getDepartmentName());
        }

        departmentMapper.updateEntity(entity, request);
        Department updated = departmentRepository.save(entity);

        log.info("Updated department id={}", updated.getId());
        return departmentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        log.debug("Deleting department id={}", id);
        Department entity = findByIdOrThrow(id);
        departmentRepository.delete(entity);
        log.info("Deleted department id={}", id);
    }

    /** Load an entity or throw a {@link ResourceNotFoundException}. */
    private Department findByIdOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }
}
