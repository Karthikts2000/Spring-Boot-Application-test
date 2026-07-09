package com.ems.leave.controller;

import com.ems.leave.dto.ApiResponse;
import com.ems.leave.dto.LeaveApplyRequest;
import com.ems.leave.dto.LeaveBalanceResponse;
import com.ems.leave.dto.LeaveDecisionRequest;
import com.ems.leave.dto.LeaveResponse;
import com.ems.leave.entity.LeaveStatus;
import com.ems.leave.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for the leave workflow, rooted at {@code /leaves}.
 */
@RestController
@RequestMapping("/leaves")
@RequiredArgsConstructor
@Tag(name = "Leave Management", description = "Apply, approve/reject and report on employee leave")
public class LeaveController {

    private final LeaveService leaveService;

    @Operation(summary = "Apply for leave",
            description = "Validates the employee via employee-service and the date range, "
                    + "then creates a PENDING leave request.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Leave applied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<LeaveResponse>> applyLeave(
            @Valid @RequestBody LeaveApplyRequest request) {
        LeaveResponse response = leaveService.applyLeave(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave applied successfully", response));
    }

    @Operation(summary = "Approve a leave request",
            description = "Approves a leave request. Only PENDING requests may be approved.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Approved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Not in PENDING state"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Leave request not found")
    })
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<LeaveResponse>> approveLeave(
            @PathVariable Long id, @Valid @RequestBody LeaveDecisionRequest decision) {
        LeaveResponse response = leaveService.approveLeave(id, decision);
        return ResponseEntity.ok(ApiResponse.success("Leave approved", response));
    }

    @Operation(summary = "Reject a leave request",
            description = "Rejects a leave request. Only PENDING requests may be rejected.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rejected"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Not in PENDING state"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Leave request not found")
    })
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LeaveResponse>> rejectLeave(
            @PathVariable Long id, @Valid @RequestBody LeaveDecisionRequest decision) {
        LeaveResponse response = leaveService.rejectLeave(id, decision);
        return ResponseEntity.ok(ApiResponse.success("Leave rejected", response));
    }

    @Operation(summary = "Get a leave request by id")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeaveResponse>> getLeave(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Leave request retrieved", leaveService.getLeave(id)));
    }

    @Operation(summary = "Leave history for an employee (paginated)")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<Page<LeaveResponse>>> getEmployeeLeaves(
            @PathVariable Long employeeId,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<LeaveResponse> page = leaveService.getLeavesByEmployee(employeeId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Leave history retrieved", page));
    }

    @Operation(summary = "List all leave requests (paginated, optional status filter) - HR view")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<LeaveResponse>>> getAllLeaves(
            @RequestParam(required = false) LeaveStatus status,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<LeaveResponse> page = leaveService.getAllLeaves(status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Leave requests retrieved", page));
    }

    @Operation(summary = "Leave balances for an employee",
            description = "Returns entitlement, used and remaining days per leave type for the current year.")
    @GetMapping("/balance/{employeeId}")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getBalances(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success("Leave balances retrieved",
                leaveService.getBalances(employeeId)));
    }
}
