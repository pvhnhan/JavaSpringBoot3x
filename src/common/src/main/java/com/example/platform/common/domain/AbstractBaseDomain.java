package com.example.platform.common.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * Base domain model: id, audit (createdBy, createdAt, updatedBy, updatedAt), soft delete (deleted).
 * Các domain model kế thừa class này để có sẵn các thuộc tính chung, không khai báo trùng.
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class AbstractBaseDomain {

    private Long id;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
    private boolean deleted;
}
