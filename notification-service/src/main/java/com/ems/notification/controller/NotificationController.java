package com.ems.notification.controller;

import com.ems.notification.dto.ApiResponse;
import com.ems.notification.dto.EmployeeCreatedRequest;
import com.ems.notification.dto.LeaveApprovedRequest;
import com.ems.notification.dto.NotificationResponse;
import com.ems.notification.dto.PayrollGeneratedRequest;
import com.ems.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for the notification service.
 *
 * <p>The {@code /notifications/events/*} endpoints let other EMS services (employee, leave,
 * payroll) notify this service synchronously over HTTP. This is the interim transport until a
 * message broker (RabbitMQ/Kafka) is introduced, at which point those services would instead
 * publish to the broker and this controller could be complemented by a broker consumer.</p>
 */
@Slf4j
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Event ingestion and notification history")
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Ingest an EMPLOYEE_CREATED event",
            description = "Called by employee-service when a new employee is created. "
                    + "Builds, persists and dispatches a welcome notification, then publishes an internal event.")
    @ApiResponses(@io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", description = "Notification created and sent",
            content = @Content(schema = @Schema(implementation = NotificationResponse.class))))
    @PostMapping("/events/employee-created")
    public ResponseEntity<ApiResponse<NotificationResponse>> employeeCreated(
            @Valid @RequestBody EmployeeCreatedRequest request) {
        log.info("Received EMPLOYEE_CREATED event for employeeId={}", request.employeeId());
        NotificationResponse response = notificationService.notifyEmployeeCreated(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee-created notification processed", response));
    }

    @Operation(summary = "Ingest a LEAVE_APPROVED event",
            description = "Called by leave-service when a leave request is approved.")
    @ApiResponses(@io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", description = "Notification created and sent",
            content = @Content(schema = @Schema(implementation = NotificationResponse.class))))
    @PostMapping("/events/leave-approved")
    public ResponseEntity<ApiResponse<NotificationResponse>> leaveApproved(
            @Valid @RequestBody LeaveApprovedRequest request) {
        log.info("Received LEAVE_APPROVED event for leaveId={}", request.leaveId());
        NotificationResponse response = notificationService.notifyLeaveApproved(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave-approved notification processed", response));
    }

    @Operation(summary = "Ingest a PAYROLL_GENERATED event",
            description = "Called by payroll-service when a payslip is generated.")
    @ApiResponses(@io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", description = "Notification created and sent",
            content = @Content(schema = @Schema(implementation = NotificationResponse.class))))
    @PostMapping("/events/payroll-generated")
    public ResponseEntity<ApiResponse<NotificationResponse>> payrollGenerated(
            @Valid @RequestBody PayrollGeneratedRequest request) {
        log.info("Received PAYROLL_GENERATED event for payrollId={}", request.payrollId());
        NotificationResponse response = notificationService.notifyPayrollGenerated(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payroll-generated notification processed", response));
    }

    @Operation(summary = "List all notifications", description = "Returns a paginated list of all notifications.")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getAll(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<NotificationResponse> page = notificationService.getAll(pageable);
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved", page));
    }

    @Operation(summary = "Get notifications for a recipient",
            description = "Returns the notification history for a given recipient (newest first).")
    @GetMapping("/recipient/{recipient}")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getByRecipient(
            @PathVariable String recipient,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<NotificationResponse> page = notificationService.getByRecipient(recipient, pageable);
        return ResponseEntity.ok(ApiResponse.success("Notification history retrieved", page));
    }
}
