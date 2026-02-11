package com.example.platform.common.entity;

/**
 * Interface cho soft delete (đánh dấu xóa, không xóa vật lý).
 */
public interface IDelete {

    boolean isDeleted();
    void setDeleted(boolean deleted);
}
