package com.ems.leave.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload used by an approver to approve or reject a leave request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveDecisionRequest {

    /** Identifier/name of the person making the decision. */
    @NotBlank(message = "decidedBy is required")
    private String decidedBy;

    /** Optional free-text comment attached to the decision. */
    private String comment;
}
