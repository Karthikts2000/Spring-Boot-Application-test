package com.ems.department;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the Department Service.
 *
 * <p>Part of the Employee Management System (EMS) microservices platform.
 * This service is fully independent and does not call other services; other
 * services (e.g. employee-service) discover and call it via Eureka/Feign.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class DepartmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DepartmentServiceApplication.class, args);
    }
}
