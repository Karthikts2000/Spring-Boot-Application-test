package com.ems.leave.mapper;

import com.ems.leave.dto.EmployeeDto;
import com.ems.leave.dto.LeaveApplyRequest;
import com.ems.leave.dto.LeaveResponse;
import com.ems.leave.entity.LeaveRequest;
import com.ems.leave.entity.LeaveStatus;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

/**
 * Plain mapping helper between {@link LeaveRequest} entities and DTOs.
 */
@Component
public class LeaveMapper {

    /**
     * Build a new PENDING entity from an apply request.
     */
    public LeaveRequest toEntity(LeaveApplyRequest request) {
        return LeaveRequest.builder()
                .employeeId(request.getEmployeeId())
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();
    }

    /**
     * Convert an entity to a response, enriching with employee info if available.
     *
     * @param entity   the persisted leave request
     * @param employee resolved employee (may be a fallback placeholder or null)
     */
    public LeaveResponse toResponse(LeaveRequest entity, EmployeeDto employee) {
        LeaveResponse.LeaveResponseBuilder builder = LeaveResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployeeId())
                .leaveType(entity.getLeaveType())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .days(calculateDays(entity))
                .reason(entity.getReason())
                .status(entity.getStatus())
                .appliedAt(entity.getAppliedAt())
                .decidedAt(entity.getDecidedAt())
                .decidedBy(entity.getDecidedBy());

        if (employee != null && employee.getId() != null) {
            builder.employeeCode(employee.getEmployeeCode())
                   .employeeName(fullName(employee));
        }
        return builder.build();
    }

    /**
     * Inclusive day count between start and end date.
     */
    public long calculateDays(LeaveRequest entity) {
        if (entity.getStartDate() == null || entity.getEndDate() == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(entity.getStartDate(), entity.getEndDate()) + 1;
    }

    private String fullName(EmployeeDto employee) {
        return (safe(employee.getFirstName()) + " " + safe(employee.getLastName())).trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
