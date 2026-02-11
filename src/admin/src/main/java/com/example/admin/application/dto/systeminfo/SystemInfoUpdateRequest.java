package com.example.admin.application.dto.systeminfo;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO - cập nhật thông tin hệ thống (request).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SystemInfoUpdateRequest {

    @Size(max = 255)
    private String systemName;
    @Size(max = 255)
    private String displayName;
    @Size(max = 500)
    private String slogan;
    @Size(max = 500)
    private String logoUrl;

    @Size(max = 255)
    private String website;
    @Size(max = 255)
    private String apiUrl;

    @Size(max = 50)
    private String phone;
    @Size(max = 500)
    private String address;
    @Size(max = 100)
    private String zalo;
    @Size(max = 255)
    private String facebook;

    @Size(max = 255)
    private String metaTitle;
    @Size(max = 500)
    private String metaDescription;
    @Size(max = 500)
    private String metaKeywords;
    @Size(max = 500)
    private String metaOgImage;
    @Size(max = 50)
    private String metaOgType;
    @Size(max = 500)
    private String metaOgUrl;
    @Size(max = 255)
    private String metaOgSiteName;
    @Size(max = 50)
    private String metaTwitterCard;
    @Size(max = 255)
    private String metaTwitterTitle;
    @Size(max = 500)
    private String metaTwitterDescription;
    @Size(max = 500)
    private String metaTwitterImage;
}
