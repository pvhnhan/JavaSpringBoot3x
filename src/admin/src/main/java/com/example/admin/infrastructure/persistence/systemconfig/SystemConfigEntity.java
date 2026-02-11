package com.example.admin.infrastructure.persistence.systemconfig;

import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "system_configs", uniqueConstraints = @UniqueConstraint(columnNames = "config_key"))
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class SystemConfigEntity extends AbstractBaseEntity {

    @Column(name = "config_key", nullable = false, unique = true, length = 255)
    private String configKey;

    @Column(name = "config_value", length = 2000)
    private String configValue;

    @Column(length = 500)
    private String description;
}
