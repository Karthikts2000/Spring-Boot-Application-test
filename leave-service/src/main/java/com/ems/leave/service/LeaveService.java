package com.ems.leave.service;

import com.ems.leave.dto.LeaveApplyRequest;
import com.ems.leave.dto.LeaveBalanceResponse;
import com.ems.leave.dto.LeaveDecisionRequest;
import com.ems.leave.dto.LeaveResponse;
import com.ems.leave.entity.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Business operations for the leave workflow.
 */
public interface LeaveService {

    /** Apply for leave. Validates the employee and date range; persists as PENDING. */
    LeaveResponse applyLeave(LeaveApplyRequest request);

    /** Approve a PENDING request (else BusinessException). */
    LeaveResponse approveLeave(Long id, LeaveDecisionRequest decision);

    /** Reject a PENDING request (else BusinessException). */
    LeaveResponse rejectLeave(Long id, LeaveDecisionRequest decision);

    /** Fetch a single request or throw ResourceNotFoundException. */
    LeaveResponse getLeave(Long id);

    /** Paginated leave history for an employee. */
    Page<LeaveResponse> getLeavesByEmployee(Long employeeId, Pageable pageable);

    /** Paginated list of all requests, optionally filtered by status. */
    Page<LeaveResponse> getAllLeaves(LeaveStatus status, Pageable pageable);

    /** Leave balances (entitlement/used/remaining) per type for the current year. */
    LeaveBalanceResponse getBalances(Long employeeId);
}
