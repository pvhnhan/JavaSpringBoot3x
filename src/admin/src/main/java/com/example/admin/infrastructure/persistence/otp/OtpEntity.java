package com.example.admin.infrastructure.persistence.otp;

import com.example.admin.infrastructure.persistence.user.UserEntity;
import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

import java.time.Instant;

/**
 * OTP gửi cho người dùng khi đăng nhập hoặc đổi mật khẩu.
 * Thời gian hết hạn (expires_at) được set theo config otp_login / otp_change_password (phút).
 */
@Entity
@Table(name = "otp_records", indexes = {
        @Index(name = "idx_otp_user_type", columnList = "user_id, otp_type"),
        @Index(name = "idx_otp_expires", columnList = "expires_at")
})
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class OtpEntity extends AbstractBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "otp_type", nullable = false, length = 50)
    private String otpType;

    @Column(name = "otp_value", nullable = false, length = 20)
    private String otpValue;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "is_used", nullable = false)
    private boolean used = false;
}
