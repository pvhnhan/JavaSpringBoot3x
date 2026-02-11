package com.example.admin.infrastructure.persistence.systeminfo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSystemInfoRepository extends JpaRepository<SystemInfoEntity, Long> {
}
