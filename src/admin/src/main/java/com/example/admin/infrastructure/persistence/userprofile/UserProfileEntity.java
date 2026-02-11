package com.example.admin.infrastructure.persistence.userprofile;

import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class UserProfileEntity extends AbstractBaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(length = 255)
    private String email;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 50)
    private String role;
}
