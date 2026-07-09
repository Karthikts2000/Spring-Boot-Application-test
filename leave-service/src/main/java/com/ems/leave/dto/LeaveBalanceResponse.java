package com.ems.leave.dto;

import com.ems.leave.entity.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Leave balances for an employee, broken down per leave type for the current year.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceResponse {

    private Long employeeId;
    private int year;
    private List<Balance> balances;

    /**
     * Per leave-type balance line.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Balance {
        private LeaveType leaveType;
        /** Total annual entitlement for this leave type. */
        private long entitlement;
        /** Sum of approved leave days consumed so far this year. */
        private long used;
        /** entitlement - used (never negative). */
        private long remaining;
    }
}
