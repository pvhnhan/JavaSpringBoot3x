package com.example.admin.infrastructure.persistence.otp;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JpaOtpRepository extends JpaRepository<OtpEntity, Long> {

    /** OTP chưa dùng, chưa hết hạn, của user và loại. */
    Optional<OtpEntity> findTopByUserIdAndOtpTypeAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
            Long userId, String otpType, Instant now);

    List<OtpEntity> findByUserIdAndOtpTypeOrderByCreatedAtDesc(Long userId, String otpType, Pageable pageable);
}
