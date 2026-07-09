package com.ems.notification.event;

import com.ems.notification.entity.NotificationType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Raised when the leave-service approves a leave request.
 */
public record LeaveApprovedEvent(
        UUID eventId,
        String recipient,
        Long leaveId,
        Long employeeId,
        String email,
        String leaveType,
        LocalDate startDate,
        LocalDate endDate,
        Instant occurredAt
) implements NotificationEvent {

    public static LeaveApprovedEvent of(Long leaveId, Long employeeId, String email,
                                        String leaveType, LocalDate startDate, LocalDate endDate) {
        return new LeaveApprovedEvent(UUID.randomUUID(), email, leaveId, employeeId, email,
                leaveType, startDate, endDate, Instant.now());
    }

    @Override
    public NotificationType type() {
        return NotificationType.LEAVE_APPROVED;
    }

    @Override
    public Map<String, Object> payload() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("leaveId", leaveId);
        map.put("employeeId", employeeId);
        map.put("email", email);
        map.put("leaveType", leaveType);
        map.put("startDate", startDate);
        map.put("endDate", endDate);
        return map;
    }
}
