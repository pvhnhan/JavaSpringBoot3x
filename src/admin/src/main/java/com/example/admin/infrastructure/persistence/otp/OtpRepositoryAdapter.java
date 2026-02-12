package com.example.admin.infrastructure.persistence.otp;

import com.example.admin.domain.model.OtpRecord;
import com.example.admin.domain.port.out.OtpRepositoryPort;
import com.example.admin.infrastructure.persistence.user.JpaUserRepository;
import com.example.platform.common.service.AuditProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class OtpRepositoryAdapter implements OtpRepositoryPort {

    private final JpaOtpRepository jpaRepository;
    private final JpaUserRepository userRepository;
    private final OtpMapper mapper;
    private final AuditProvider auditProvider;

    @Autowired
    public OtpRepositoryAdapter(JpaOtpRepository jpaRepository,
                                 JpaUserRepository userRepository,
                                 OtpMapper mapper,
                                 AuditProvider auditProvider) {
        this.jpaRepository = jpaRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.auditProvider = auditProvider;
    }

    @Override
    @Transactional
    public OtpRecord save(OtpRecord otp) {
        OtpEntity entity = mapper.toEntity(otp);
        userRepository.findById(otp.getUserId()).ifPresent(entity::setUser);
        String username = auditProvider.currentUsername();
        if (entity.getId() == null) entity.setCreatedBy(username);
        entity.setUpdatedBy(username);
        OtpEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<OtpRecord> findValidByUserIdAndType(Long userId, String otpType) {
        return jpaRepository.findTopByUserIdAndOtpTypeAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                        userId, otpType, Instant.now())
                .map(mapper::toDomain);
    }

    @Override
    public List<OtpRecord> findByUserIdAndType(Long userId, String otpType, int limit) {
        return jpaRepository.findByUserIdAndOtpTypeOrderByCreatedAtDesc(
                        userId, otpType, PageRequest.of(0, limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void markUsed(Long otpId) {
        jpaRepository.findById(otpId).ifPresent(e -> {
            e.setUsed(true);
            e.setUpdatedBy(auditProvider.currentUsername());
            jpaRepository.save(e);
        });
    }
}
