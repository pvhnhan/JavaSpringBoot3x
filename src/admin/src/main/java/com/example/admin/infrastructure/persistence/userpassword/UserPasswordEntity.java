package com.example.admin.infrastructure.persistence.userpassword;

import com.example.admin.infrastructure.persistence.user.UserEntity;
import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

/**
 * Mật khẩu của người dùng. Mỗi user tại mỗi thời điểm chỉ có duy nhất 1 mật khẩu hiện tại (is_current=true).
 * Khi cập nhật mật khẩu, lưu vết mật khẩu cũ (is_current=false).
 */
@Entity
@Table(name = "user_passwords", indexes = {
        @Index(name = "idx_user_passwords_user_current", columnList = "user_id, is_current")
})
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class UserPasswordEntity extends AbstractBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "is_current", nullable = false)
    private boolean current = true;
}
