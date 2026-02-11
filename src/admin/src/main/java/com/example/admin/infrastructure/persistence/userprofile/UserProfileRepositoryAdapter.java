package com.example.admin.infrastructure.persistence.userprofile;

import com.example.admin.domain.model.UserProfile;
import com.example.admin.domain.port.out.UserProfileRepositoryPort;
import com.example.platform.common.service.AuditProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter - UserProfileRepositoryPort -> JPA.
 */
@Component
public class UserProfileRepositoryAdapter implements UserProfileRepositoryPort {

    private final JpaUserProfileRepository jpaRepository;
    private final UserProfileMapper mapper;
    private final AuditProvider auditProvider;

    @Autowired
    public UserProfileRepositoryAdapter(JpaUserProfileRepository jpaRepository, UserProfileMapper mapper, AuditProvider auditProvider) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.auditProvider = auditProvider;
    }

    @Override
    public List<UserProfile> findAll(int page, int size) {
        return jpaRepository.findAll(PageRequest.of(page, size))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<UserProfile> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UserProfile> findByUsername(String username) {
        return jpaRepository.findByUsername(username).map(mapper::toDomain);
    }

    @Override
    public UserProfile save(UserProfile user) {
        UserProfileEntity entity = mapper.toEntity(user);
        String username = auditProvider.currentUsername();
        if (entity.getId() == null) entity.setCreatedBy(username);
        entity.setUpdatedBy(username);
        UserProfileEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.findById(id).ifPresent(entity -> {
            entity.setDeleted(true);
            entity.setUpdatedBy(auditProvider.currentUsername());
            jpaRepository.save(entity);
        });
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}
