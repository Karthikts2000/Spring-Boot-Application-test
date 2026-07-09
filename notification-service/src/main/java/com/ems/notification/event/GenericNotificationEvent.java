package com.ems.notification.event;

import com.ems.notification.entity.NotificationType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Catch-all event for ad-hoc notifications that do not correspond to a specific
 * business domain event. Included so the sealed hierarchy is closed while still
 * allowing free-form notifications.
 */
public record GenericNotificationEvent(
        UUID eventId,
        String recipient,
        String subject,
        String body,
        Instant occurredAt
) implements NotificationEvent {

    public static GenericNotificationEvent of(String recipient, String subject, String body) {
        return new GenericNotificationEvent(UUID.randomUUID(), recipient, subject, body, Instant.now());
    }

    @Override
    public NotificationType type() {
        return NotificationType.GENERIC;
    }

    @Override
    public Map<String, Object> payload() {
        return Map.of("subject", subject, "body", body);
    }
}
