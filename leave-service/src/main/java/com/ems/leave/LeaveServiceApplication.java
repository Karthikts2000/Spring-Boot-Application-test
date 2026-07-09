package com.ems.leave;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point for the EMS Leave Service.
 *
 * <p>Responsible for leave application, approval/rejection workflow and
 * leave-balance reporting. Registers with Eureka for discovery and uses
 * OpenFeign (backed by Resilience4j circuit breakers) to talk to the
 * employee-service.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class LeaveServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeaveServiceApplication.class, args);
    }
}
