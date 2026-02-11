package com.example.admin.infrastructure.config;

import com.example.admin.domain.model.AppRuntimeInfo;
import com.example.admin.domain.port.out.AppRuntimeInfoProviderPort;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.time.Instant;

/**
 * Adapter - thông tin runtime từ Environment và JVM.
 */
@Component
public class AppRuntimeInfoProviderAdapter implements AppRuntimeInfoProviderPort {

    private final Environment env;

    public AppRuntimeInfoProviderAdapter(Environment env) {
        this.env = env;
    }

    @Override
    public AppRuntimeInfo get() {
        String appName = env.getProperty("spring.application.name", "admin");
        String version = env.getProperty("info.app.version", "1.0.0");
        String[] activeProfiles = env.getActiveProfiles().length > 0
                ? env.getActiveProfiles()
                : env.getDefaultProfiles();
        String environment = String.join(",", activeProfiles);
        String javaVersion = System.getProperty("java.version", "unknown");
        Instant startTime = Instant.ofEpochMilli(ManagementFactory.getRuntimeMXBean().getStartTime());
        return AppRuntimeInfo.builder()
                .applicationName(appName)
                .version(version)
                .environment(environment)
                .javaVersion(javaVersion)
                .startTime(startTime)
                .build();
    }
}
