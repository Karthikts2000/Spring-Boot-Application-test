package com.ems.notification.entity;

/**
 * The category of a notification, matching the domain events supported by the EMS platform.
 */
public enum NotificationType {
    EMPLOYEE_CREATED,
    LEAVE_APPROVED,
    PAYROLL_GENERATED,
    GENERIC
}
