package com.example.admin.application.usecase;

import com.example.admin.application.dto.systemconfig.SystemConfigDto;
import com.example.admin.application.mapper.SystemConfigDtoMapper;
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
    private final SystemConfigDtoMapper systemConfigDtoMapper;

    public ConfigManagementUseCase(SystemConfigRepositoryPort configRepository,
                                   SystemConfigDtoMapper systemConfigDtoMapper) {
        this.configRepository = configRepository;
        this.systemConfigDtoMapper = systemConfigDtoMapper;
    }

    public List<SystemConfigDto> listAll() {
        return configRepository.findAll().stream()
                .map(systemConfigDtoMapper::toDto)
                .toList();
    }

    public SystemConfigDto getByKey(String key) {
        return configRepository.findByKey(key)
                .map(systemConfigDtoMapper::toDto)
                .orElse(null);
    }

    public SystemConfigDto set(String key, String value, String description) {
        SystemConfig config = configRepository.findByKey(key)
                .orElse(SystemConfig.builder().configKey(key).build());
        config.setConfigValue(value);
        config.setDescription(description);
        config.setUpdatedAt(java.time.Instant.now());
        SystemConfig saved = configRepository.save(config);
        return systemConfigDtoMapper.toDto(saved);
    }

    public boolean deleteByKey(String key) {
        if (configRepository.findByKey(key).isEmpty()) return false;
        configRepository.deleteByKey(key);
        return true;
    }
}
