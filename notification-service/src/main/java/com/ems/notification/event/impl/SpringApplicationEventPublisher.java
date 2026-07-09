package com.ems.notification.event.impl;

import com.ems.notification.event.NotificationEvent;
import com.ems.notification.event.NotificationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * DEFAULT, in-process {@link NotificationEventPublisher} backed by Spring's
 * {@link ApplicationEventPublisher}.
 *
 * <p>Events published here are delivered synchronously (or asynchronously if the listener is
 * {@code @Async}) to any {@code @EventListener} within the same JVM — see
 * {@link com.ems.notification.listener.NotificationEventListener}.</p>
 *
 * <h3>Swapping the transport</h3>
 * <p>This is the default publisher. To move to RabbitMQ/Kafka, define your own
 * {@link NotificationEventPublisher} bean (e.g. a {@code RabbitNotificationEventPublisher}
 * using {@code RabbitTemplate}) and annotate it {@code @Primary} so it replaces this
 * default — no other code changes required.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpringApplicationEventPublisher implements NotificationEventPublisher {

    private final ApplicationEventPublisher delegate;

    @Override
    public void publish(NotificationEvent event) {
        log.debug("Publishing {} (eventId={}) via in-process ApplicationEventPublisher",
                event.type(), event.eventId());
        // TODO [messaging]: replace this delegate call with
        //   rabbitTemplate.convertAndSend(exchange, routingKey, event)
        //   or kafkaTemplate.send(topic, event.recipient(), event)
        // in an alternative NotificationEventPublisher implementation.
        delegate.publishEvent(event);
    }
}
