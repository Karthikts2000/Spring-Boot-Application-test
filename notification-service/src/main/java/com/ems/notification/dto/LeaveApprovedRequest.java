package com.ems.notification.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request body for the leave-approved event endpoint.
 */
@Schema(description = "Payload published by leave-service when a leave request is approved")
public record LeaveApprovedRequest(

        @Schema(example = "5001")
        @NotNull(message = "leaveId is required")
        Long leaveId,

        @Schema(example = "101")
        @NotNull(message = "employeeId is required")
        Long employeeId,

        @Schema(example = "jane.doe@ems.com")
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @Schema(example = "ANNUAL")
        @NotBlank(message = "leaveType is required")
        String leaveType,

        @Schema(example = "2026-07-10")
        @NotNull(message = "startDate is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,

        @Schema(example = "2026-07-15")
        @NotNull(message = "endDate is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate
) {
}
