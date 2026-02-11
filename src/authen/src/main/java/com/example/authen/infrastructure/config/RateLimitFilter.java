package com.example.authen.infrastructure.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limit filter - per client IP, using Bucket4j.
 */
@Order(1)
public class RateLimitFilter extends OncePerRequestFilter {

    /** 429 Too Many Requests (RFC 6585) - not defined in HttpServletResponse. */
    private static final int SC_TOO_MANY_REQUESTS = 429;

    private final RateLimitProperties properties;
    private final UrlPathHelper pathHelper = new UrlPathHelper();
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    public RateLimitFilter(RateLimitProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        if (!properties.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }
        String path = pathHelper.getPathWithinApplication(request);
        if (excluded(path)) {
            filterChain.doFilter(request, response);
            return;
        }
        if (!included(path)) {
            filterChain.doFilter(request, response);
            return;
        }
        String key = clientKey(request);
        Bucket bucket = cache.computeIfAbsent(key, k -> createBucket());
        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(SC_TOO_MANY_REQUESTS);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded\"}");
        }
    }

    private boolean included(String path) {
        List<String> include = properties.getIncludePatterns();
        if (include == null || include.isEmpty()) return true;
        return include.stream().anyMatch(p -> matchAnt(p, path));
    }

    private boolean excluded(String path) {
        List<String> exclude = properties.getExcludePatterns();
        if (exclude == null) return false;
        return exclude.stream().anyMatch(p -> matchAnt(p, path));
    }

    private boolean matchAnt(String pattern, String path) {
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return path.equals(prefix) || path.startsWith(prefix + "/");
        }
        if (pattern.endsWith("/*")) {
            String prefix = pattern.substring(0, pattern.length() - 2);
            return path.startsWith(prefix + "/") && path.substring(prefix.length() + 1).indexOf('/') == -1;
        }
        return path.equals(pattern);
    }

    private String clientKey(HttpServletRequest request) {
        String xForwarded = request.getHeader("X-Forwarded-For");
        if (xForwarded != null && !xForwarded.isBlank()) {
            return xForwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    private Bucket createBucket() {
        Bandwidth limit = Bandwidth.classic(properties.getCapacity(),
                Refill.greedy(properties.getCapacity(), Duration.ofSeconds(properties.getWindowSeconds())));
        return Bucket.builder().addLimit(limit).build();
    }
}
