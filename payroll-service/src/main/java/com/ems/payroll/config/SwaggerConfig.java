package com.ems.payroll.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI configuration for the Payroll microservice.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI payrollOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payroll Service API")
                        .description("Payroll generation and management API for the Employee Management System (EMS) platform.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("EMS Platform Team")
                                .email("ems-support@ems.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
