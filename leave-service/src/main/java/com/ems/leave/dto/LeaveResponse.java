package com.ems.leave.dto;

import com.ems.leave.entity.LeaveStatus;
import com.ems.leave.entity.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Full representation of a leave request returned to clients, enriched with
 * employee information resolved from employee-service and the computed day count.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveResponse {

    private Long id;
    private Long employeeId;

    // Enriched employee info (from employee-service)
    private String employeeCode;
    private String employeeName;

    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;

    /** Inclusive number of days covered by this request. */
    private long days;

    private String reason;
    private LeaveStatus status;
    private LocalDateTime appliedAt;
    private LocalDateTime decidedAt;
    private String decidedBy;
}
