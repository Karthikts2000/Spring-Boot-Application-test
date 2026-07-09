package com.ems.notification.event;

import com.ems.notification.entity.NotificationType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Base contract for every domain event that can trigger a notification.
 *
 * <p>Implemented as a sealed interface so the set of supported events is explicit and
 * exhaustively checkable. Concrete events are immutable Java {@code record}s carrying
 * their strongly-typed payload while also exposing a generic {@link #payload()} map for
 * transport serialization.</p>
 *
 * <h3>Transport independence</h3>
 * <p>A {@code NotificationEvent} is a plain domain object with no coupling to any
 * messaging technology. It can be:</p>
 * <ul>
 *   <li>published in-process via Spring's {@code ApplicationEventPublisher} (current default), or</li>
 *   <li>serialized to JSON and sent to a RabbitMQ exchange / Kafka topic in the future.</li>
 * </ul>
 * The {@link #eventId()}, {@link #type()}, {@link #recipient()}, {@link #payload()} and
 * {@link #occurredAt()} fields are all a broker would need to reconstruct the event.
 */
public sealed interface NotificationEvent
        permits EmployeeCreatedEvent, LeaveApprovedEvent, PayrollGeneratedEvent, GenericNotificationEvent {

    /** Globally-unique identifier for idempotency / de-duplication across transports. */
    UUID eventId();

    /** The notification category this event maps to. */
    NotificationType type();

    /** Email address or employee identifier that should receive the notification. */
    String recipient();

    /** Generic, transport-friendly view of the event payload. */
    Map<String, Object> payload();

    /** When the event occurred. */
    Instant occurredAt();
}
