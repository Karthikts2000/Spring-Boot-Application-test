package com.ems.leave.dto;

import com.ems.leave.entity.LeaveType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Payload for applying for leave.
 *
 * <p>Note: the constraint that {@code endDate >= startDate} is a cross-field
 * rule enforced in the service layer (throws {@link com.ems.leave.exception.ValidationException}).</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveApplyRequest {

    @NotNull(message = "employeeId is required")
    private Long employeeId;

    @NotNull(message = "leaveType is required")
    private LeaveType leaveType;

    @NotNull(message = "startDate is required")
    @FutureOrPresent(message = "startDate must be today or in the future")
    private LocalDate startDate;

    @NotNull(message = "endDate is required")
    @FutureOrPresent(message = "endDate must be today or in the future")
    private LocalDate endDate;

    @NotBlank(message = "reason is required")
    private String reason;
}
