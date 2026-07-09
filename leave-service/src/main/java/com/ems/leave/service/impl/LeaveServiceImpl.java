package com.ems.leave.service.impl;

import com.ems.leave.client.EmployeeClient;
import com.ems.leave.config.LeaveProperties;
import com.ems.leave.dto.EmployeeDto;
import com.ems.leave.dto.LeaveApplyRequest;
import com.ems.leave.dto.LeaveBalanceResponse;
import com.ems.leave.dto.LeaveDecisionRequest;
import com.ems.leave.dto.LeaveResponse;
import com.ems.leave.entity.LeaveRequest;
import com.ems.leave.entity.LeaveStatus;
import com.ems.leave.entity.LeaveType;
import com.ems.leave.exception.BusinessException;
import com.ems.leave.exception.ResourceNotFoundException;
import com.ems.leave.exception.ValidationException;
import com.ems.leave.mapper.LeaveMapper;
import com.ems.leave.repository.LeaveRequestRepository;
import com.ems.leave.service.LeaveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Default implementation of the leave workflow.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository repository;
    private final EmployeeClient employeeClient;
    private final LeaveMapper mapper;
    private final LeaveProperties leaveProperties;

    @Override
    @Transactional
    public LeaveResponse applyLeave(LeaveApplyRequest request) {
        log.info("Applying leave for employeeId={} type={}", request.getEmployeeId(), request.getLeaveType());

        // Cross-field validation: end must not precede start
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("endDate must be on or after startDate");
        }

        // Verify the employee exists via employee-service (Feign + fallback).
        // employee-service wraps its payload in an ApiResponse envelope; unwrap the data.
        var employeeResponse = employeeClient.getEmployeeById(request.getEmployeeId());
        EmployeeDto employee = employeeResponse != null ? employeeResponse.getData() : null;
        if (employee == null || employee.getId() == null) {
            throw new ResourceNotFoundException(
                    "Employee not found or employee-service unavailable for id: " + request.getEmployeeId());
        }

        LeaveRequest entity = mapper.toEntity(request);
        LeaveRequest saved = repository.save(entity);
        log.info("Leave request {} created with status PENDING", saved.getId());
        return mapper.toResponse(saved, employee);
    }

    @Override
    @Transactional
    public LeaveResponse approveLeave(Long id, LeaveDecisionRequest decision) {
        LeaveRequest entity = findEntity(id);
        assertPending(entity, "approve");

        entity.setStatus(LeaveStatus.APPROVED);
        entity.setDecidedAt(LocalDateTime.now());
        entity.setDecidedBy(decision.getDecidedBy());
        LeaveRequest saved = repository.save(entity);
        log.info("Leave request {} approved by {}", id, decision.getDecidedBy());
        return mapper.toResponse(saved, resolveEmployee(saved.getEmployeeId()));
    }

    @Override
    @Transactional
    public LeaveResponse rejectLeave(Long id, LeaveDecisionRequest decision) {
        LeaveRequest entity = findEntity(id);
        assertPending(entity, "reject");

        entity.setStatus(LeaveStatus.REJECTED);
        entity.setDecidedAt(LocalDateTime.now());
        entity.setDecidedBy(decision.getDecidedBy());
        LeaveRequest saved = repository.save(entity);
        log.info("Leave request {} rejected by {}", id, decision.getDecidedBy());
        return mapper.toResponse(saved, resolveEmployee(saved.getEmployeeId()));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveResponse getLeave(Long id) {
        LeaveRequest entity = findEntity(id);
        return mapper.toResponse(entity, resolveEmployee(entity.getEmployeeId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveResponse> getLeavesByEmployee(Long employeeId, Pageable pageable) {
        EmployeeDto employee = resolveEmployee(employeeId);
        return repository.findByEmployeeId(employeeId, pageable)
                .map(entity -> mapper.toResponse(entity, employee));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveResponse> getAllLeaves(LeaveStatus status, Pageable pageable) {
        Page<LeaveRequest> page = (status == null)
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        // Enrich each row with its employee (resolved individually).
        return page.map(entity -> mapper.toResponse(entity, resolveEmployee(entity.getEmployeeId())));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveBalanceResponse getBalances(Long employeeId) {
        int year = LocalDate.now().getYear();
        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);

        // All APPROVED leave for this employee starting within the current year.
        List<LeaveRequest> approved = repository.findByEmployeeIdAndStatusAndStartDateBetween(
                employeeId, LeaveStatus.APPROVED, yearStart, yearEnd);

        List<LeaveBalanceResponse.Balance> balances = new ArrayList<>();
        for (LeaveType type : LeaveType.values()) {
            long entitlement = leaveProperties.entitlementFor(type);
            long used = approved.stream()
                    .filter(r -> r.getLeaveType() == type)
                    .mapToLong(this::inclusiveDays)
                    .sum();
            long remaining = Math.max(0, entitlement - used);
            balances.add(LeaveBalanceResponse.Balance.builder()
                    .leaveType(type)
                    .entitlement(entitlement)
                    .used(used)
                    .remaining(remaining)
                    .build());
        }

        return LeaveBalanceResponse.builder()
                .employeeId(employeeId)
                .year(year)
                .balances(balances)
                .build();
    }

    // ----- helpers -------------------------------------------------------

    private LeaveRequest findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));
    }

    private void assertPending(LeaveRequest entity, String action) {
        if (entity.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException(
                    "Cannot " + action + " leave request " + entity.getId()
                            + " because its status is " + entity.getStatus());
        }
    }

    private long inclusiveDays(LeaveRequest r) {
        return ChronoUnit.DAYS.between(r.getStartDate(), r.getEndDate()) + 1;
    }

    /**
     * Best-effort employee lookup for response enrichment. Never fails the
     * request: the Feign fallback returns a placeholder if the service is down.
     */
    private EmployeeDto resolveEmployee(Long employeeId) {
        try {
            var response = employeeClient.getEmployeeById(employeeId);
            return response != null ? response.getData() : null;
        } catch (Exception ex) {
            log.warn("Failed to resolve employee {} for enrichment: {}", employeeId, ex.getMessage());
            return null;
        }
    }
}
