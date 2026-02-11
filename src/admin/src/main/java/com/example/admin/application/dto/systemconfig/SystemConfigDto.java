package com.example.admin.application.dto.systemconfig;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * DTO - cấu hình chung (key-value).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfigDto {

    private Long id;
    private String configKey;
    private String configValue;
    private String description;
    private Instant updatedAt;
}
