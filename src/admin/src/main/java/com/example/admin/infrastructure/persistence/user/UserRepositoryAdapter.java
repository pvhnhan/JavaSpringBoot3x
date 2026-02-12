package com.example.admin.infrastructure.persistence.user;

import com.example.admin.domain.model.User;
import com.example.admin.domain.port.out.UserRepositoryPort;
import com.example.platform.common.service.AuditProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter - UserRepositoryPort -> JPA.
 */
@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final JpaUserRepository jpaRepository;
    private final UserMapper mapper;
    private final AuditProvider auditProvider;

    @Autowired
    public UserRepositoryAdapter(JpaUserRepository jpaRepository, UserMapper mapper, AuditProvider auditProvider) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
        this.auditProvider = auditProvider;
    }

    @Override
    public List<User> findAll(int page, int size) {
        return jpaRepository.findAll(PageRequest.of(page, size))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaRepository.findByUsername(username).map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        String username = auditProvider.currentUsername();
        if (entity.getId() == null) entity.setCreatedBy(username);
        entity.setUpdatedBy(username);
        UserEntity saved = jpaRepository.save(entity);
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
