package com.example.admin.infrastructure.persistence.systeminfo;

import com.example.admin.domain.model.SystemInfo;
import com.example.admin.domain.port.out.SystemInfoRepositoryPort;
import com.example.platform.common.service.AuditProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SystemInfoRepositoryAdapter implements SystemInfoRepositoryPort {

    private static final Long SINGLETON_ID = 1L;

    private final JpaSystemInfoRepository jpaRepository;
    private final SystemInfoMapper mapper;
    private final AuditProvider auditProvider;

    @Autowired
    public SystemInfoRepositoryAdapter(JpaSystemInfoRepository jpaRepository, SystemInfoMapper mapper, AuditProvider auditProvider) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.auditProvider = auditProvider;
    }

    @Override
    public Optional<SystemInfo> find() {
        return jpaRepository.findById(SINGLETON_ID).map(mapper::toDomain);
    }

    @Override
    public SystemInfo save(SystemInfo systemInfo) {
        SystemInfoEntity entity = mapper.toEntity(systemInfo);
        entity.setId(SINGLETON_ID);
        String username = auditProvider.currentUsername();
        if (entity.getCreatedAt() == null) entity.setCreatedBy(username);
        entity.setUpdatedBy(username);
        SystemInfoEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
