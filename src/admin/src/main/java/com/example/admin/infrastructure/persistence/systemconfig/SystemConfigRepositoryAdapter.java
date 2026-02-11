package com.example.admin.infrastructure.persistence.systemconfig;

import com.example.admin.domain.model.SystemConfig;
import com.example.admin.domain.port.out.SystemConfigRepositoryPort;
import com.example.platform.common.service.AuditProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class SystemConfigRepositoryAdapter implements SystemConfigRepositoryPort {

    private final JpaSystemConfigRepository jpaRepository;
    private final SystemConfigMapper mapper;
    private final AuditProvider auditProvider;

    @Autowired
    public SystemConfigRepositoryAdapter(JpaSystemConfigRepository jpaRepository, SystemConfigMapper mapper, AuditProvider auditProvider) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.auditProvider = auditProvider;
    }

    @Override
    public List<SystemConfig> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<SystemConfig> findByKey(String key) {
        return jpaRepository.findByConfigKey(key).map(mapper::toDomain);
    }

    @Override
    public SystemConfig save(SystemConfig config) {
        SystemConfigEntity entity = mapper.toEntity(config);
        String username = auditProvider.currentUsername();
        if (entity.getId() == null) entity.setCreatedBy(username);
        entity.setUpdatedBy(username);
        SystemConfigEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void deleteByKey(String key) {
        jpaRepository.findByConfigKey(key).ifPresent(entity -> {
            entity.setDeleted(true);
            entity.setUpdatedBy(auditProvider.currentUsername());
            jpaRepository.save(entity);
        });
    }
}
