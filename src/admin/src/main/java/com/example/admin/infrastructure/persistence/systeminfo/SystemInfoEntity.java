package com.example.admin.infrastructure.persistence.systeminfo;

import com.example.platform.common.entity.AbstractBaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "system_info")
@Getter
@Setter
@NoArgsConstructor
@Where(clause = "is_deleted = false")
public class SystemInfoEntity extends AbstractBaseEntity {

    @Column(name = "system_name", length = 255)
    private String systemName;
    @Column(name = "display_name", length = 255)
    private String displayName;
    @Column(length = 500)
    private String slogan;
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    @Column(length = 255)
    private String website;
    @Column(name = "api_url", length = 255)
    private String apiUrl;
    @Column(length = 50)
    private String phone;
    @Column(length = 500)
    private String address;
    @Column(length = 100)
    private String zalo;
    @Column(length = 255)
    private String facebook;
    @Column(name = "meta_title", length = 255)
    private String metaTitle;
    @Column(name = "meta_description", length = 500)
    private String metaDescription;
    @Column(name = "meta_keywords", length = 500)
    private String metaKeywords;
    @Column(name = "meta_og_image", length = 500)
    private String metaOgImage;
    @Column(name = "meta_og_type", length = 50)
    private String metaOgType;
    @Column(name = "meta_og_url", length = 500)
    private String metaOgUrl;
    @Column(name = "meta_og_site_name", length = 255)
    private String metaOgSiteName;
    @Column(name = "meta_twitter_card", length = 50)
    private String metaTwitterCard;
    @Column(name = "meta_twitter_title", length = 255)
    private String metaTwitterTitle;
    @Column(name = "meta_twitter_description", length = 500)
    private String metaTwitterDescription;
    @Column(name = "meta_twitter_image", length = 500)
    private String metaTwitterImage;
}
