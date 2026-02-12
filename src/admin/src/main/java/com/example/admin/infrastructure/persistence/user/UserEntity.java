package com.example.admin.infrastructure.persistence.user;

import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class UserEntity extends AbstractBaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(length = 255)
    private String email;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(length = 50)
    private String role;

    /** true = đã đổi mật khẩu, false = chưa đổi (bắt buộc đổi khi đăng nhập lần đầu). */
    @Column(name = "is_change_password", nullable = false)
    private boolean changePassword = false;
}
