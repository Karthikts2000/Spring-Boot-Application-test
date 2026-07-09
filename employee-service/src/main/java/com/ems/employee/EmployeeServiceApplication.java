package com.ems.employee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point for the Employee microservice.
 *
 * <p>Enables:
 * <ul>
 *     <li>Eureka service discovery ({@link EnableDiscoveryClient})</li>
 *     <li>Declarative Feign REST clients ({@link EnableFeignClients}) used to call department-service</li>
 * </ul>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class EmployeeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
