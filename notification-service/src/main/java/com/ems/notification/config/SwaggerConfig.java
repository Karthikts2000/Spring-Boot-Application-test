package com.ems.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI configuration for the notification service.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI notificationServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EMS Notification Service API")
                        .description("Event-driven notification service for the Employee Management System. "
                                + "Receives domain events (employee created, leave approved, payroll generated) "
                                + "over REST, persists a notification and dispatches it. Designed to plug into "
                                + "RabbitMQ/Kafka without changing business logic.")
                        .version("1.0.0")
                        .contact(new Contact().name("EMS Platform Team").email("ems-platform@ems.com"))
                        .license(new License().name("Apache 2.0")));
    }
}
