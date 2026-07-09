package com.ems.leave.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI metadata for the leave-service.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI leaveServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EMS Leave Service API")
                        .description("Leave application, approval workflow and balance reporting "
                                + "for the Employee Management System.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("EMS Platform Team")
                                .email("ems-platform@cognizant.com"))
                        .license(new License().name("Apache 2.0")));
    }
}
