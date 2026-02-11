package com.example.authen.infrastructure.persistence.user;

import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

/**
 * JPA entity - User (infrastructure adapter for domain User).
 * Kế thừa AbstractBaseEntity: id, createdBy, createdAt, updatedBy, updatedAt, isDeleted.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class UserEntity extends AbstractBaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(length = 255)
    private String email;

    @Column(nullable = false)
    private boolean active = true;
}
