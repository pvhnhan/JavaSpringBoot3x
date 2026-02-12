package com.example.admin.infrastructure.persistence.userpassword;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaUserPasswordRepository extends JpaRepository<UserPasswordEntity, Long> {

    Optional<UserPasswordEntity> findByUserIdAndCurrentTrue(Long userId);

    List<UserPasswordEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
