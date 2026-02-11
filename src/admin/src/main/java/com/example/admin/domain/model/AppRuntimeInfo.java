package com.example.admin.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Domain value object - thông tin runtime (app version, Java, start time).
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppRuntimeInfo {

    private String applicationName;
    private String version;
    private String environment;
    private String javaVersion;
    private Instant startTime;
}
