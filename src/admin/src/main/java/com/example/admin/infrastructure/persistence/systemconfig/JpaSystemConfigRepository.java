package com.example.admin.infrastructure.persistence.systemconfig;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaSystemConfigRepository extends JpaRepository<SystemConfigEntity, Long> {

    Optional<SystemConfigEntity> findByConfigKey(String configKey);

    void deleteByConfigKey(String configKey);
}
