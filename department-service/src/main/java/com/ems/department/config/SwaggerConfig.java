package com.ems.department.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration for the Department Service.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI departmentServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Department Service API")
                        .description("REST API for managing departments in the Employee Management System (EMS)")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("EMS Platform Team")
                                .email("ems-platform@ems.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
