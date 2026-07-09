package com.ems.notification.event;

import com.ems.notification.entity.NotificationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Raised when the payroll-service generates a payslip for an employee.
 */
public record PayrollGeneratedEvent(
        UUID eventId,
        String recipient,
        Long payrollId,
        Long employeeId,
        String email,
        String salaryMonth,
        BigDecimal netSalary,
        Instant occurredAt
) implements NotificationEvent {

    public static PayrollGeneratedEvent of(Long payrollId, Long employeeId, String email,
                                           String salaryMonth, BigDecimal netSalary) {
        return new PayrollGeneratedEvent(UUID.randomUUID(), email, payrollId, employeeId, email,
                salaryMonth, netSalary, Instant.now());
    }

    @Override
    public NotificationType type() {
        return NotificationType.PAYROLL_GENERATED;
    }

    @Override
    public Map<String, Object> payload() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("payrollId", payrollId);
        map.put("employeeId", employeeId);
        map.put("email", email);
        map.put("salaryMonth", salaryMonth);
        map.put("netSalary", netSalary);
        return map;
    }
}
