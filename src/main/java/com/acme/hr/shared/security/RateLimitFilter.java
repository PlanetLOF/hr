package com.acme.hr.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fixed-window, per-client-IP rate limit for the REST API.
 *
 * <p>In-memory and therefore per instance: adequate for a single-node
 * deployment. When running multiple instances, move the counters to a
 * shared store (e.g. Redis) as discussed.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_TRACKED_CLIENTS = 10_000;

    private final boolean enabled;
    private final int requestsPerMinute;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(@Value("${app.security.rate-limit.enabled:true}") boolean enabled,
                           @Value("${app.security.rate-limit.requests-per-minute:120}") int requestsPerMinute) {
        this.enabled = enabled;
        this.requestsPerMinute = requestsPerMinute;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !enabled || !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!tryAcquire(request.getRemoteAddr())) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/problem+json");
            response.getWriter().write("""
                    {"type":"about:blank","title":"Too Many Requests","status":429,\
                    "detail":"Rate limit exceeded. Retry later."}""");
            return;
        }
        filterChain.doFilter(request, response);
    }

    boolean tryAcquire(String clientKey) {
        long currentMinute = System.currentTimeMillis() / 60_000;
        if (windows.size() > MAX_TRACKED_CLIENTS) {
            windows.entrySet().removeIf(e -> e.getValue().minute != currentMinute);
        }
        Window window = windows.computeIfAbsent(clientKey, key -> new Window());
        synchronized (window) {
            if (window.minute != currentMinute) {
                window.minute = currentMinute;
                window.count.set(0);
            }
            return window.count.incrementAndGet() <= requestsPerMinute;
        }
    }

    private static final class Window {
        private long minute = -1;
        private final AtomicInteger count = new AtomicInteger();
    }
}
