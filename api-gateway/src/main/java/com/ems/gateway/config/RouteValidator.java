package com.ems.gateway.config;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

/**
 * Decides whether an incoming request must carry a valid JWT.
 *
 * <p>Authentication and documentation endpoints are open; everything else is
 * secured. Keeping this list in one place avoids scattering security decisions
 * across the filter logic.</p>
 */
@Component
public class RouteValidator {

    /**
     * Endpoints that do NOT require authentication (prefix match).
     */
    public static final List<String> OPEN_ENDPOINTS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/validate",
            "/eureka",
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs"
    );

    /**
     * @return {@code true} when the request targets a secured endpoint that
     * requires a valid JWT.
     */
    public final Predicate<ServerHttpRequest> isSecured =
            request -> OPEN_ENDPOINTS.stream()
                    .noneMatch(uri -> request.getURI().getPath().startsWith(uri));
}
