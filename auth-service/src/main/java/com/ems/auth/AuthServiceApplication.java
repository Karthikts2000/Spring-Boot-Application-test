package com.ems.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the EMS Auth Service.
 *
 * <p>Responsible for user registration, authentication (JWT issuance) and
 * token validation used by the API Gateway and other downstream services.</p>
 *
 * <p>Note: JPA auditing is enabled in {@link com.ems.auth.config.JpaConfig}
 * rather than here, so web-slice tests ({@code @WebMvcTest}) do not attempt to
 * bootstrap the JPA metamodel.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
