package com.ems.notification.service.impl;

import com.ems.notification.dto.EmployeeCreatedRequest;
import com.ems.notification.dto.LeaveApprovedRequest;
import com.ems.notification.dto.NotificationResponse;
import com.ems.notification.dto.PayrollGeneratedRequest;
import com.ems.notification.entity.Notification;
import com.ems.notification.entity.NotificationChannel;
import com.ems.notification.entity.NotificationStatus;
import com.ems.notification.event.EmployeeCreatedEvent;
import com.ems.notification.event.GenericNotificationEvent;
import com.ems.notification.event.LeaveApprovedEvent;
import com.ems.notification.event.NotificationEvent;
import com.ems.notification.event.NotificationEventPublisher;
import com.ems.notification.event.PayrollGeneratedEvent;
import com.ems.notification.repository.NotificationRepository;
import com.ems.notification.service.NotificationDispatcher;
import com.ems.notification.service.NotificationService;
import com.ems.notification.util.NotificationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Default {@link NotificationService} implementation.
 *
 * <h3>Processing flow</h3>
 * <ol>
 *   <li>A REST endpoint (or, in future, a broker consumer) builds a {@link NotificationEvent}.</li>
 *   <li>{@link #process(NotificationEvent)} builds a {@link Notification} from the event,
 *       persists it as {@link NotificationStatus#PENDING}, asks the {@link NotificationDispatcher}
 *       to deliver it, then marks it {@link NotificationStatus#SENT} / {@link NotificationStatus#FAILED}.</li>
 *   <li>The event is additionally re-published on the {@link NotificationEventPublisher} seam so
 *       other in-process observers (and future broker subscribers) can react.</li>
 * </ol>
 *
 * <h3>Event-driven / messaging note</h3>
 * <p>Today the REST endpoints persist synchronously (via {@link #process(NotificationEvent)}) so
 * callers get an immediate {@link NotificationResponse}, and the published event is consumed
 * in-process for observation. To move to a fully asynchronous broker model:</p>
 * <ul>
 *   <li>Have the REST endpoints only {@code publisher.publish(event)} (return 202/ack), and</li>
 *   <li>Let the broker consumer ({@code @RabbitListener}/{@code @KafkaListener}) invoke
 *       {@link #handle(NotificationEvent)} — which already delegates to {@link #process}.</li>
 * </ul>
 * No changes to the persistence/dispatch logic below are required.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;
    private final NotificationDispatcher dispatcher;
    private final NotificationEventPublisher eventPublisher;
    private final NotificationMapper mapper;

    // ---------------------------------------------------------------------
    // Event handling (transport-agnostic)
    // ---------------------------------------------------------------------

    /**
     * {@link com.ems.notification.event.NotificationEventHandler} entry point. Delegates to
     * {@link #process(NotificationEvent)}; provided for broker consumers that do not need the
     * returned entity.
     */
    @Override
    public void handle(NotificationEvent event) {
        process(event);
    }

    @Override
    @Transactional
    public Notification process(NotificationEvent event) {
        // 1. Build and persist the notification in PENDING state.
        Notification notification = Notification.builder()
                .recipient(event.recipient())
                .type(event.type())
                .channel(channelFor(event))
                .subject(subjectFor(event))
                .message(messageFor(event))
                .status(NotificationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        notification = repository.save(notification);

        // 2. Dispatch (log-based today; SMTP/SMS/push later) and record the outcome.
        boolean delivered = dispatcher.dispatch(notification);
        if (delivered) {
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } else {
            notification.setStatus(NotificationStatus.FAILED);
        }
        notification = repository.save(notification);

        log.info("Processed {} notification id={} for recipient='{}' -> status={}",
                event.type(), notification.getId(), notification.getRecipient(), notification.getStatus());
        return notification;
    }

    // ---------------------------------------------------------------------
    // REST-facing operations
    // ---------------------------------------------------------------------

    @Override
    public NotificationResponse notifyEmployeeCreated(EmployeeCreatedRequest request) {
        EmployeeCreatedEvent event = EmployeeCreatedEvent.of(
                request.employeeId(), request.employeeCode(), request.name(), request.email());
        return processAndBroadcast(event);
    }

    @Override
    public NotificationResponse notifyLeaveApproved(LeaveApprovedRequest request) {
        LeaveApprovedEvent event = LeaveApprovedEvent.of(
                request.leaveId(), request.employeeId(), request.email(),
                request.leaveType(), request.startDate(), request.endDate());
        return processAndBroadcast(event);
    }

    @Override
    public NotificationResponse notifyPayrollGenerated(PayrollGeneratedRequest request) {
        PayrollGeneratedEvent event = PayrollGeneratedEvent.of(
                request.payrollId(), request.employeeId(), request.email(),
                request.salaryMonth(), request.netSalary());
        return processAndBroadcast(event);
    }

    /**
     * Persist + dispatch the event for an immediate response, then re-publish it on the
     * pluggable event seam for any additional in-process observers / future broker subscribers.
     */
    private NotificationResponse processAndBroadcast(NotificationEvent event) {
        Notification notification = process(event);
        eventPublisher.publish(event);
        return mapper.toResponse(notification);
    }

    // ---------------------------------------------------------------------
    // Queries
    // ---------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getByRecipient(String recipient, Pageable pageable) {
        return repository.findByRecipientOrderByCreatedAtDesc(recipient, pageable).map(mapper::toResponse);
    }

    // ---------------------------------------------------------------------
    // Content derivation (single source of truth for both REST + broker paths)
    // ---------------------------------------------------------------------

    private NotificationChannel channelFor(NotificationEvent event) {
        // Business events carry an email address, so default them to EMAIL; ad-hoc events stay IN_APP.
        return switch (event) {
            case EmployeeCreatedEvent ignored -> NotificationChannel.EMAIL;
            case LeaveApprovedEvent ignored -> NotificationChannel.EMAIL;
            case PayrollGeneratedEvent ignored -> NotificationChannel.EMAIL;
            case GenericNotificationEvent ignored -> NotificationChannel.IN_APP;
        };
    }

    private String subjectFor(NotificationEvent event) {
        return switch (event) {
            case EmployeeCreatedEvent e -> "Welcome to EMS, " + e.name() + "!";
            case LeaveApprovedEvent e -> "Your " + e.leaveType() + " leave has been approved";
            case PayrollGeneratedEvent e -> "Payslip available for " + e.salaryMonth();
            case GenericNotificationEvent e -> e.subject();
        };
    }

    private String messageFor(NotificationEvent event) {
        return switch (event) {
            case EmployeeCreatedEvent e -> String.format(
                    "Hello %s, your employee profile has been created (code: %s, id: %d). Welcome aboard!",
                    e.name(), e.employeeCode(), e.employeeId());
            case LeaveApprovedEvent e -> String.format(
                    "Your %s leave from %s to %s (request #%d) has been approved.",
                    e.leaveType(), e.startDate(), e.endDate(), e.leaveId());
            case PayrollGeneratedEvent e -> String.format(
                    "Your payslip for %s has been generated. Net salary: %s (payroll #%d).",
                    e.salaryMonth(), e.netSalary(), e.payrollId());
            case GenericNotificationEvent e -> e.body();
        };
    }
}
