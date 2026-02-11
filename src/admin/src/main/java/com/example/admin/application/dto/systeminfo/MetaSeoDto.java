package com.example.admin.application.dto.systeminfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO - các thẻ meta phục vụ SEO (thuộc SystemInfo).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetaSeoDto {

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
}
