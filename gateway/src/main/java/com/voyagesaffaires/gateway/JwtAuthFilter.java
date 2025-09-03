package com.voyagesaffaires.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final byte[] key;

    public JwtAuthFilter(@Value("${jwt.secret}") String secret) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest req = exchange.getRequest();
        String path = req.getURI().getPath();
        // Public paths (Swagger and docs through gateway too)
        if (path.startsWith("/api/auth/")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/swagger/")
                || path.equals("/openapi.json")) {
            return chain.filter(exchange);
        }
        // Allow IA HTTP GET calls and docs
        if ((path.startsWith("/api/ia/") || path.startsWith("/swagger/ia/"))
                && req.getMethod() != null && req.getMethod().name().equals("GET")) {
            return chain.filter(exchange);
        }
        List<String> authHeaders = req.getHeaders().getOrEmpty("Authorization");
        if (authHeaders.isEmpty() || !authHeaders.get(0).startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        String token = authHeaders.get(0).substring(7);
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(Keys.hmacShaKeyFor(key)).build().parseClaimsJws(token).getBody();
            // Optionally propagate claims as headers
            ServerHttpRequest mutated = exchange.getRequest().mutate()
                    .header("X-Auth-User", claims.getSubject())
                    .header("X-Auth-Role", String.valueOf(claims.get("role")))
                    .header("X-Auth-Uid", String.valueOf(claims.get("uid")))
                    .header("X-Auth-CompanyId", String.valueOf(claims.getOrDefault("companyId", "")))
                    .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() { return -1; }
}
