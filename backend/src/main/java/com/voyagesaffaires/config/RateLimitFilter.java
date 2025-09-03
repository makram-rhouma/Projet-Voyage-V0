package com.voyagesaffaires.config;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Refill;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter implements Filter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private Bucket resolveBucket(String key, int capacity, int tokensPerMinute) {
        return buckets.computeIfAbsent(key, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(capacity, Refill.greedy(tokensPerMinute, Duration.ofMinutes(1))))
                .build());
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI();
        Bucket bucket = null;
        if (path.startsWith("/api/auth")) {
            bucket = resolveBucket("auth:" + req.getRemoteAddr(), 10, 10);
        } else if (path.startsWith("/api/ia/chat")) {
            bucket = resolveBucket("chat:" + req.getRemoteAddr(), 20, 20);
        }
        if (bucket != null && !bucket.tryConsume(1)) {
            ((HttpServletResponse) response).setStatus(429);
            response.getWriter().write("Too Many Requests");
            return;
        }
        chain.doFilter(request, response);
    }
}
