package com.ems.notification.event;

import com.ems.notification.entity.NotificationType;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Raised when the employee-service creates a new employee.
 */
public record EmployeeCreatedEvent(
        UUID eventId,
        String recipient,
        Long employeeId,
        String employeeCode,
        String name,
        String email,
        Instant occurredAt
) implements NotificationEvent {

    /**
     * Convenience factory that assigns an event id / timestamp and routes to the email recipient.
     */
    public static EmployeeCreatedEvent of(Long employeeId, String employeeCode, String name, String email) {
        return new EmployeeCreatedEvent(UUID.randomUUID(), email, employeeId, employeeCode, name, email, Instant.now());
    }

    @Override
    public NotificationType type() {
        return NotificationType.EMPLOYEE_CREATED;
    }

    @Override
    public Map<String, Object> payload() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("employeeId", employeeId);
        map.put("employeeCode", employeeCode);
        map.put("name", name);
        map.put("email", email);
        return map;
    }
}
