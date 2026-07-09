package com.ems.notification.service;

import com.ems.notification.dto.EmployeeCreatedRequest;
import com.ems.notification.dto.LeaveApprovedRequest;
import com.ems.notification.dto.NotificationResponse;
import com.ems.notification.dto.PayrollGeneratedRequest;
import com.ems.notification.entity.Notification;
import com.ems.notification.event.NotificationEvent;
import com.ems.notification.event.NotificationEventHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Core application service for notifications.
 *
 * <p>Also acts as the transport-agnostic {@link NotificationEventHandler}: whatever consumes
 * events (the in-process {@code NotificationEventListener} today, a RabbitMQ/Kafka listener
 * tomorrow) funnels them into {@link #handle(NotificationEvent)} which delegates to
 * {@link #process(NotificationEvent)}.</p>
 */
public interface NotificationService extends NotificationEventHandler {

    /**
     * Persist and dispatch a notification for the given event.
     *
     * @param event the domain event
     * @return the persisted {@link Notification} (with final status)
     */
    Notification process(NotificationEvent event);

    /** Handle an employee-created event received over REST. */
    NotificationResponse notifyEmployeeCreated(EmployeeCreatedRequest request);

    /** Handle a leave-approved event received over REST. */
    NotificationResponse notifyLeaveApproved(LeaveApprovedRequest request);

    /** Handle a payroll-generated event received over REST. */
    NotificationResponse notifyPayrollGenerated(PayrollGeneratedRequest request);

    /** List all notifications (paginated). */
    Page<NotificationResponse> getAll(Pageable pageable);

    /** Return the notification history for a recipient (paginated, newest first). */
    Page<NotificationResponse> getByRecipient(String recipient, Pageable pageable);
}
