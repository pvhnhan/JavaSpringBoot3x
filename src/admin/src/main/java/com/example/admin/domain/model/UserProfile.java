package com.example.admin.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Domain entity - thông tin người dùng dùng cho quản trị.
 * Audit: createdBy, createdAt, updatedBy, updatedAt; soft delete: deleted.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    private Long id;
    private String username;
    private String email;
    private boolean active;
    private String role;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
    private boolean deleted;
}
