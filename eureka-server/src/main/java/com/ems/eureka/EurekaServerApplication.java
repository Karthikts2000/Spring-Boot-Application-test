package com.ems.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * EMS Service Discovery.
 *
 * <p>Netflix Eureka registry where every EMS microservice registers itself and
 * discovers its peers. The API Gateway and all Feign clients resolve service
 * instances (by {@code spring.application.name}) through this registry, which
 * removes the need for hard-coded host/port wiring between services.</p>
 */
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
