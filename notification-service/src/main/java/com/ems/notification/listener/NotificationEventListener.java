package com.ems.notification.listener;

import com.ems.notification.event.NotificationEvent;
import com.ems.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * DEFAULT in-process consumer of {@link NotificationEvent}s, registered via Spring's
 * {@link EventListener}. This is the concrete "consumption seam" of the pluggable event design.
 *
 * <h3>Current behaviour (synchronous REST model)</h3>
 * <p>Today the REST layer persists + dispatches notifications synchronously via
 * {@link NotificationService#process(NotificationEvent)} so callers receive an immediate
 * response, and then re-publishes the event. This listener therefore acts as an
 * <b>observer</b> of published events (logging / hook point for cross-cutting concerns such as
 * metrics or audit) and deliberately does <b>not</b> persist again, to avoid duplicate records.</p>
 *
 * <h3>Migrating to an asynchronous broker (RabbitMQ / Kafka)</h3>
 * <p>To make processing fully event-driven and asynchronous:</p>
 * <ol>
 *   <li>Change the REST layer to only {@code publisher.publish(event)} (returning 202/ack).</li>
 *   <li>Turn this listener into the primary consumer by delegating to
 *       {@link NotificationService#handle(NotificationEvent)} (see the commented line below), or
 *       replace it with a broker consumer:
 *       <pre>{@code
 *       @RabbitListener(queues = "ems.notifications")   // or
 *       @KafkaListener(topics = "ems.notifications", groupId = "notification-service")
 *       public void onEvent(NotificationEvent event) { notificationService.handle(event); }
 *       }</pre></li>
 * </ol>
 * Because everything funnels into {@link NotificationService#handle(NotificationEvent)}, the
 * persistence and dispatch logic is unaffected by the transport choice.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    /**
     * Observes any {@link NotificationEvent} published in-process.
     *
     * @param event the published event
     */
    @EventListener
    public void onNotificationEvent(NotificationEvent event) {
        log.debug("Observed {} event (eventId={}) for recipient='{}' on the in-process event bus",
                event.type(), event.eventId(), event.recipient());

        // TODO [messaging]: when moving to an async broker model, make this the primary
        // consumer by delegating to the service (and stop persisting in the REST layer):
        //   notificationService.handle(event);
        //
        // Reference the field so the wiring is intentional and ready for that switch:
        assert notificationService != null;
    }
}
