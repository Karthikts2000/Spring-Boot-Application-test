package com.ems.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the EMS Notification Service.
 *
 * <p>This microservice is responsible for building, persisting and dispatching
 * notifications triggered by domain events raised across the Employee Management
 * System (e.g. employee created, leave approved, payroll generated).</p>
 *
 * <p>It is designed to be <b>message-broker agnostic</b>: today events are received
 * synchronously over REST and re-published in-process using Spring's
 * {@link org.springframework.context.ApplicationEventPublisher}. A RabbitMQ or Kafka
 * transport can be introduced later purely by swapping the
 * {@link com.ems.notification.event.NotificationEventPublisher} bean.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
