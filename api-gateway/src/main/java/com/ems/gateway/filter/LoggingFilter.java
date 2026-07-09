package com.ems.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Global filter that guarantees a correlation id on every request and emits a
 * structured access log line at the edge.
 *
 * <p>If the client did not provide {@code X-Correlation-Id}, one is generated
 * and forwarded downstream so a single request can be traced across all
 * microservices (complementing the Micrometer/Zipkin trace id).</p>
 */
@Slf4j
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        String correlationId = request.getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        final String cid = correlationId;

        ServerHttpRequest mutated = request.mutate()
                .header(CORRELATION_ID_HEADER, cid)
                .build();
        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, cid);

        long start = System.nanoTime();
        log.info("--> [{}] {} {}", cid, request.getMethod(), request.getURI().getPath());

        return chain.filter(exchange.mutate().request(mutated).build())
                .doOnSuccess(v -> log.info("<-- [{}] {} {} status={} ({} ms)",
                        cid,
                        request.getMethod(),
                        request.getURI().getPath(),
                        exchange.getResponse().getStatusCode(),
                        (System.nanoTime() - start) / 1_000_000));
    }

    @Override
    public int getOrder() {
        // Highest precedence so the correlation id exists for all later filters.
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
