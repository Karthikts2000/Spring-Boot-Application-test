package com.ems.notification.service;

import com.ems.notification.entity.Notification;

/**
 * Abstraction over the actual delivery of a persisted {@link Notification}.
 *
 * <p>Separating "build + persist" (owned by {@link NotificationService}) from "deliver"
 * (owned by a dispatcher) lets us plug in real transports — an SMTP {@code EmailSender},
 * an SMS gateway, a push provider — without touching business logic. The current default,
 * {@link com.ems.notification.service.impl.LoggingNotificationDispatcher}, simply logs the
 * message and reports success.</p>
 */
public interface NotificationDispatcher {

    /**
     * Attempt to deliver the given notification.
     *
     * @param notification the notification to deliver
     * @return {@code true} if delivery succeeded, {@code false} otherwise
     */
    boolean dispatch(Notification notification);
}
