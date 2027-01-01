package org.example.ag_service.security;

import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtCookieGatewayFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtCookieGatewayFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        if (path.startsWith("/auth/")
                || path.startsWith("/oauth2/")
                || path.startsWith("/login")
                || path.startsWith("/ws")
                || path.startsWith("/eureka/**")
                || path.startsWith("/actuator/**")) {
            return chain.filter(exchange);
        }

        String token = null;

        // ✅ 1. Try Authorization Header (Flutter / Mobile)
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        // ✅ 2. Fallback to Cookie (Web)
        if (token == null) {
            HttpCookie jwtCookie = exchange.getRequest()
                    .getCookies()
                    .getFirst("JWT");

            if (jwtCookie != null) {
                token = jwtCookie.getValue();
            }
        }

        // ❌ No token found
        if (token == null) {
            System.out.println("jwt token was not found in the request");
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            Claims claims = jwtUtil.extractClaims(token);

            ServerHttpRequest mutatedRequest =
                    exchange.getRequest()
                            .mutate()
                            .header("X-User-Email", claims.getSubject())
                            .header("X-User-Role", claims.get("role").toString())
                            .header("X-User-Id", claims.get("userId").toString())
                            .build();
            System.out.println("user verified by api gateway");
            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1; // BEFORE routing
    }
}
