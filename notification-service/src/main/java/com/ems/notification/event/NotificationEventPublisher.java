package com.ems.notification.event;

/**
 * Abstraction for publishing {@link NotificationEvent}s to whatever transport the platform uses.
 *
 * <p>This is the single seam that decouples the rest of the application from the messaging
 * technology. Business code (controllers/services) only ever depends on this interface and
 * never on Spring events, RabbitMQ or Kafka directly.</p>
 *
 * <h3>Current implementation</h3>
 * <p>{@link com.ems.notification.event.impl.SpringApplicationEventPublisher} publishes events
 * in-process using Spring's {@code ApplicationEventPublisher}. They are consumed by
 * {@link NotificationEventListener} via {@code @EventListener} within the same JVM.</p>
 *
 * <h3>Swapping to a broker (RabbitMQ / Kafka) later</h3>
 * <p>Introducing a real broker requires <b>no change to business logic</b>. You only:</p>
 * <ol>
 *   <li>Add the broker starter to {@code pom.xml}
 *       ({@code spring-boot-starter-amqp} or {@code spring-kafka}).</li>
 *   <li>Provide a new {@code NotificationEventPublisher} bean that serializes the event and
 *       calls {@code RabbitTemplate.convertAndSend(...)} / {@code KafkaTemplate.send(...)}.
 *       Mark it {@code @Primary} (or remove the {@code @ConditionalOnMissingBean} default) so
 *       it replaces {@link com.ems.notification.event.impl.SpringApplicationEventPublisher}.</li>
 *   <li>Replace the in-process {@link NotificationEventListener} with a broker consumer
 *       ({@code @RabbitListener} / {@code @KafkaListener}) that deserializes the event and
 *       delegates to the same {@link com.ems.notification.service.NotificationService}.</li>
 * </ol>
 * Because both sides talk in terms of {@link NotificationEvent}, the persistence and
 * dispatch logic remain untouched.
 */
public interface NotificationEventPublisher {

    /**
     * Publish a domain event so it can be handled asynchronously (or in-process today).
     *
     * @param event the notification event to publish; never {@code null}
     */
    void publish(NotificationEvent event);
}
