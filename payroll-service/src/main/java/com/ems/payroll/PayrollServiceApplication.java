package com.ems.payroll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point for the Payroll microservice.
 *
 * <p>Part of the Employee Management System (EMS) platform. Registers with Eureka,
 * exposes REST endpoints under {@code /payroll} and calls the employee-service via Feign.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class PayrollServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayrollServiceApplication.class, args);
    }
}
