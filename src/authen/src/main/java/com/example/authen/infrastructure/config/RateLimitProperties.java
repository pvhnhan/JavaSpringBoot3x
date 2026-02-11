package com.example.authen.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Rate limit config - bind từ configs/ratelimit.yml (app.ratelimit.*).
 * Được inject vào {@link RateLimitFilter} và {@link RateLimitConfig}.
 */
@Component
@ConfigurationProperties(prefix = "app.ratelimit")
@Getter
@Setter
public class RateLimitProperties {

    private boolean enabled = true;
    private int capacity = 50;
    private int windowSeconds = 60;
    private List<String> includePatterns = new ArrayList<>(List.of("/api/**"));
    private List<String> excludePatterns = new ArrayList<>(List.of("/actuator/health", "/v3/api-docs/**", "/swagger-ui/**"));
}
