package com.ems.notification.event;

/**
 * Transport-agnostic handler contract for consuming {@link NotificationEvent}s.
 *
 * <p>Whatever the transport (in-process Spring events today, RabbitMQ/Kafka tomorrow), the
 * consumer side ultimately funnels every event into a single {@link #handle(NotificationEvent)}
 * method. This keeps the "what to do with an event" logic in one place and independent of the
 * "how the event arrived" concern.</p>
 *
 * <p>The default {@link com.ems.notification.service.NotificationService} implements this
 * contract by persisting and dispatching the notification.</p>
 */
public interface NotificationEventHandler {

    /**
     * Handle an incoming notification event (persist + dispatch).
     *
     * @param event the event to process
     */
    void handle(NotificationEvent event);
}
