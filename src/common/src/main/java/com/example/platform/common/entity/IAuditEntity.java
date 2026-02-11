package com.example.platform.common.entity;

import java.time.Instant;

/**
 * Interface cho audit: người tạo/sửa và thời điểm.
 */
public interface IAuditEntity {

    String getCreatedBy();
    void setCreatedBy(String createdBy);

    Instant getCreatedAt();
    void setCreatedAt(Instant createdAt);

    String getUpdatedBy();
    void setUpdatedBy(String updatedBy);

    Instant getUpdatedAt();
    void setUpdatedAt(Instant updatedAt);
}
