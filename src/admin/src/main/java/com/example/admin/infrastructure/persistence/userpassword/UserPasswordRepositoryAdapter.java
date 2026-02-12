package com.example.admin.infrastructure.persistence.userpassword;

import com.example.admin.domain.model.UserPassword;
import com.example.admin.domain.port.out.UserPasswordRepositoryPort;
import com.example.admin.infrastructure.persistence.user.JpaUserRepository;
import com.example.platform.common.service.AuditProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class UserPasswordRepositoryAdapter implements UserPasswordRepositoryPort {

    private final JpaUserPasswordRepository jpaRepository;
    private final JpaUserRepository userRepository;
    private final UserPasswordMapper mapper;
    private final AuditProvider auditProvider;

    @Autowired
    public UserPasswordRepositoryAdapter(JpaUserPasswordRepository jpaRepository,
                                         JpaUserRepository userRepository,
                                         UserPasswordMapper mapper,
                                         AuditProvider auditProvider) {
        this.jpaRepository = jpaRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.auditProvider = auditProvider;
    }

    @Override
    public Optional<UserPassword> findCurrentByUserId(Long userId) {
        return jpaRepository.findByUserIdAndCurrentTrue(userId)
                .map(mapper::toDomain);
    }

    @Override
    public List<UserPassword> findHistoryByUserId(Long userId, int limit) {
        return jpaRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public UserPassword save(UserPassword userPassword) {
        UserPasswordEntity entity = mapper.toEntity(userPassword);
        userRepository.findById(userPassword.getUserId()).ifPresent(entity::setUser);
        String username = auditProvider.currentUsername();
        if (entity.getId() == null) entity.setCreatedBy(username);
        entity.setUpdatedBy(username);
        UserPasswordEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void unsetCurrentByUserId(Long userId) {
        jpaRepository.findByUserIdAndCurrentTrue(userId).ifPresent(e -> {
            e.setCurrent(false);
            e.setUpdatedBy(auditProvider.currentUsername());
            jpaRepository.save(e);
        });
    }
}
