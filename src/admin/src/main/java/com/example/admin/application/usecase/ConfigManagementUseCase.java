package com.example.admin.application.usecase;

import com.example.admin.application.dto.systemconfig.SystemConfigDto;
import com.example.admin.domain.model.SystemConfig;
import com.example.admin.domain.port.out.SystemConfigRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case - quản trị cấu hình chung (list, get by key, set, delete).
 */
@Service
public class ConfigManagementUseCase {

    private final SystemConfigRepositoryPort configRepository;

    public ConfigManagementUseCase(SystemConfigRepositoryPort configRepository) {
        this.configRepository = configRepository;
    }

    public List<SystemConfigDto> listAll() {
        return configRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public SystemConfigDto getByKey(String key) {
        return configRepository.findByKey(key)
                .map(this::toDto)
                .orElse(null);
    }

    public SystemConfigDto set(String key, String value, String description) {
        SystemConfig config = configRepository.findByKey(key)
                .orElse(SystemConfig.builder().configKey(key).build());
        config.setConfigValue(value);
        config.setDescription(description);
        config.setUpdatedAt(java.time.Instant.now());
        SystemConfig saved = configRepository.save(config);
        return toDto(saved);
    }

    public boolean deleteByKey(String key) {
        if (configRepository.findByKey(key).isEmpty()) return false;
        configRepository.deleteByKey(key);
        return true;
    }

    private SystemConfigDto toDto(SystemConfig c) {
        return SystemConfigDto.builder()
                .id(c.getId())
                .configKey(c.getConfigKey())
                .configValue(c.getConfigValue())
                .description(c.getDescription())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
