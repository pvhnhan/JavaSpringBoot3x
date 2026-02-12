package com.example.admin.application.mapper;

import com.example.admin.application.dto.systemconfig.SystemConfigDto;
import com.example.admin.domain.model.SystemConfig;
import org.springframework.stereotype.Component;

/**
 * Mapper Domain -> DTO: SystemConfig -> SystemConfigDto.
 */
@Component
public class SystemConfigDtoMapper {

    public SystemConfigDto toDto(SystemConfig c) {
        if (c == null) return null;
        return SystemConfigDto.builder()
                .id(c.getId())
                .configKey(c.getConfigKey())
                .configValue(c.getConfigValue())
                .description(c.getDescription())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
