package com.ems.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * EMS API Gateway.
 *
 * <p>The single, public entry point for the whole platform. Responsibilities:</p>
 * <ul>
 *     <li>Route incoming {@code /api/**} traffic to the correct microservice
 *         instance discovered through Eureka (client-side load balancing via
 *         {@code lb://} URIs).</li>
 *     <li>Validate the JWT (issued by auth-service) before forwarding a request,
 *         so downstream services can trust the {@code X-Auth-User}/{@code X-Auth-Role}
 *         headers this gateway injects.</li>
 *     <li>Attach a correlation id and emit structured access logs for distributed
 *         tracing.</li>
 * </ul>
 *
 * <p>Business services are never exposed directly; only the gateway port is
 * published, which enforces the "no direct access from the frontend" rule.</p>
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
