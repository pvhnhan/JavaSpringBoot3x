package com.example.authen.infrastructure.persistence.user;

import com.example.authen.domain.model.User;
import com.example.authen.domain.port.out.UserRepositoryPort;
import com.example.platform.common.service.AuditProvider;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adapter: maps between domain User and UserEntity via MapStruct, delegates to JPA.
 */
@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final JpaUserRepository jpaUserRepository;
    private final UserMapper userMapper;
    private final AuditProvider auditProvider;

    public UserRepositoryAdapter(JpaUserRepository jpaUserRepository, UserMapper userMapper, AuditProvider auditProvider) {
        this.jpaUserRepository = jpaUserRepository;
        this.userMapper = userMapper;
        this.auditProvider = auditProvider;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaUserRepository.findByUsername(username)
                .map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaUserRepository.findById(id)
                .map(userMapper::toDomain);
    }

    @Override
    public User save(User user) {
        UserEntity entity = userMapper.toEntity(user);
        String username = auditProvider.currentUsername();
        if (entity.getId() == null) {
            entity.setCreatedBy(username);
        }
        entity.setUpdatedBy(username);
        UserEntity saved = jpaUserRepository.save(entity);
        return userMapper.toDomain(saved);
    }
}
