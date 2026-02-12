package com.example.admin.application.mapper;

import com.example.admin.application.dto.systeminfo.MetaSeoDto;
import com.example.admin.application.dto.systeminfo.SystemInfoDto;
import com.example.admin.domain.model.AppRuntimeInfo;
import com.example.admin.domain.model.SystemInfo;
import org.springframework.stereotype.Component;

/**
 * Mapper Domain -> DTO: SystemInfo + AppRuntimeInfo -> SystemInfoDto.
 */
@Component
public class SystemInfoDtoMapper {

    public SystemInfoDto toDto(SystemInfo info, AppRuntimeInfo runtime) {
        if (info == null) return null;
        MetaSeoDto meta = MetaSeoDto.builder()
                .metaTitle(info.getMetaTitle())
                .metaDescription(info.getMetaDescription())
                .metaKeywords(info.getMetaKeywords())
                .metaOgImage(info.getMetaOgImage())
                .metaOgType(info.getMetaOgType())
                .metaOgUrl(info.getMetaOgUrl())
                .metaOgSiteName(info.getMetaOgSiteName())
                .metaTwitterCard(info.getMetaTwitterCard())
                .metaTwitterTitle(info.getMetaTwitterTitle())
                .metaTwitterDescription(info.getMetaTwitterDescription())
                .metaTwitterImage(info.getMetaTwitterImage())
                .build();
        return SystemInfoDto.builder()
                .id(info.getId())
                .systemName(info.getSystemName())
                .displayName(info.getDisplayName())
                .slogan(info.getSlogan())
                .logoUrl(info.getLogoUrl())
                .website(info.getWebsite())
                .apiUrl(info.getApiUrl())
                .phone(info.getPhone())
                .address(info.getAddress())
                .zalo(info.getZalo())
                .facebook(info.getFacebook())
                .metaSeo(meta)
                .updatedAt(info.getUpdatedAt())
                .applicationName(runtime != null ? runtime.getApplicationName() : null)
                .version(runtime != null ? runtime.getVersion() : null)
                .environment(runtime != null ? runtime.getEnvironment() : null)
                .javaVersion(runtime != null ? runtime.getJavaVersion() : null)
                .startTime(runtime != null ? runtime.getStartTime() : null)
                .build();
    }
}
