package com.example.admin.application.dto.systeminfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * DTO - thông tin hệ thống: tên, hiển thị, slogan, logo, website, API, liên hệ, meta SEO + runtime.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemInfoDto {

    private Long id;

    private String systemName;
    private String displayName;
    private String slogan;
    private String logoUrl;

    private String website;
    private String apiUrl;

    private String phone;
    private String address;
    private String zalo;
    private String facebook;

    private MetaSeoDto metaSeo;

    private Instant updatedAt;

    /** Thông tin runtime (app version, Java, start time) */
    private String applicationName;
    private String version;
    private String environment;
    private String javaVersion;
    private Instant startTime;
}
