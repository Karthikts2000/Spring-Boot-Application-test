package com.ems.gateway.filter;

import com.ems.gateway.config.RouteValidator;
import com.ems.gateway.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Global gateway filter that enforces JWT authentication for secured routes.
 *
 * <p>For every secured request (see {@link RouteValidator}) it:</p>
 * <ol>
 *     <li>Requires an {@code Authorization: Bearer <token>} header.</li>
 *     <li>Validates the token locally against the shared HS256 secret.</li>
 *     <li>Propagates the authenticated identity to downstream services via the
 *         {@code X-Auth-User} and {@code X-Auth-Role} headers, so services can do
 *         fine-grained role checks without re-parsing the JWT.</li>
 * </ol>
 *
 * <p>Rejected requests are short-circuited with 401 and never reach a
 * downstream service.</p>
 */
@Slf4j
@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private final RouteValidator routeValidator;
    private final JwtService jwtService;

    public AuthenticationFilter(RouteValidator routeValidator, JwtService jwtService) {
        this.routeValidator = routeValidator;
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // Open endpoints (login, register, docs) pass straight through.
        if (!routeValidator.isSecured.test(request)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Missing or malformed Authorization header");
        }

        String token = authHeader.substring(7);
        if (!jwtService.isValid(token)) {
            return onError(exchange, "Invalid or expired JWT token");
        }

        // Enrich the request with the authenticated identity for downstream use.
        String username = jwtService.extractUsername(token);
        String role = jwtService.extractRole(token);
        ServerHttpRequest mutated = request.mutate()
                .header("X-Auth-User", username)
                .header("X-Auth-Role", role)
                .build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message) {
        log.warn("Gateway auth rejected request to {} : {}",
                exchange.getRequest().getURI().getPath(), message);
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        String body = """
                {"status":401,"error":"Unauthorized","message":"%s","path":"%s"}"""
                .formatted(message, exchange.getRequest().getURI().getPath());
        var buffer = exchange.getResponse().bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // Run before routing but after the correlation-id filter.
        return -1;
    }
}
