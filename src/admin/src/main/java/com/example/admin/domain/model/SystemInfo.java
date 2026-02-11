package com.example.admin.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Domain entity - thông tin hệ thống: tên, hiển thị, slogan, logo, website, API, liên hệ, meta SEO.
 * Audit: createdBy, createdAt, updatedBy, updatedAt; soft delete: deleted.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemInfo {

    private Long id;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private boolean deleted;

    /** Tên hệ thống */
    private String systemName;
    /** Tên hiển thị */
    private String displayName;
    /** Slogan */
    private String slogan;
    /** Logo - URL ảnh */
    private String logoUrl;

    private String website;
    private String apiUrl;

    /** Số điện thoại */
    private String phone;
    /** Địa chỉ */
    private String address;
    private String zalo;
    private String facebook;

    /** Meta SEO */
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
    private String metaOgImage;
    private String metaOgType;
    private String metaOgUrl;
    private String metaOgSiteName;
    private String metaTwitterCard;
    private String metaTwitterTitle;
    private String metaTwitterDescription;
    private String metaTwitterImage;

    private Instant updatedAt;
}
