package com.example.admin.application.usecase;

import com.example.admin.application.dto.systeminfo.MetaSeoDto;
import com.example.admin.application.dto.systeminfo.SystemInfoDto;
import com.example.admin.application.dto.systeminfo.SystemInfoUpdateRequest;
import com.example.admin.domain.model.AppRuntimeInfo;
import com.example.admin.domain.model.SystemInfo;
import com.example.admin.domain.port.out.AppRuntimeInfoProviderPort;
import com.example.admin.domain.port.out.SystemInfoRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case - lấy và cập nhật thông tin hệ thống.
 */
@Service
public class SystemInfoUseCase {

    private final SystemInfoRepositoryPort systemInfoRepository;
    private final AppRuntimeInfoProviderPort runtimeInfoProvider;

    public SystemInfoUseCase(SystemInfoRepositoryPort systemInfoRepository,
                              AppRuntimeInfoProviderPort runtimeInfoProvider) {
        this.systemInfoRepository = systemInfoRepository;
        this.runtimeInfoProvider = runtimeInfoProvider;
    }

    public SystemInfoDto get() {
        SystemInfo info = systemInfoRepository.find()
                .orElseGet(this::defaultSystemInfo);
        AppRuntimeInfo runtime = runtimeInfoProvider.get();
        return toDto(info, runtime);
    }

    public SystemInfoDto update(SystemInfoUpdateRequest request) {
        SystemInfo existing = systemInfoRepository.find()
                .orElseGet(this::defaultSystemInfo);
        applyRequest(existing, request);
        SystemInfo saved = systemInfoRepository.save(existing);
        AppRuntimeInfo runtime = runtimeInfoProvider.get();
        return toDto(saved, runtime);
    }

    private SystemInfo defaultSystemInfo() {
        return SystemInfo.builder()
                .systemName("Platform")
                .displayName("Hệ thống Platform")
                .slogan("")
                .logoUrl("")
                .website("")
                .apiUrl("")
                .phone("")
                .address("")
                .zalo("")
                .facebook("")
                .build();
    }

    private void applyRequest(SystemInfo info, SystemInfoUpdateRequest r) {
        if (r.getSystemName() != null) info.setSystemName(r.getSystemName());
        if (r.getDisplayName() != null) info.setDisplayName(r.getDisplayName());
        if (r.getSlogan() != null) info.setSlogan(r.getSlogan());
        if (r.getLogoUrl() != null) info.setLogoUrl(r.getLogoUrl());
        if (r.getWebsite() != null) info.setWebsite(r.getWebsite());
        if (r.getApiUrl() != null) info.setApiUrl(r.getApiUrl());
        if (r.getPhone() != null) info.setPhone(r.getPhone());
        if (r.getAddress() != null) info.setAddress(r.getAddress());
        if (r.getZalo() != null) info.setZalo(r.getZalo());
        if (r.getFacebook() != null) info.setFacebook(r.getFacebook());
        if (r.getMetaTitle() != null) info.setMetaTitle(r.getMetaTitle());
        if (r.getMetaDescription() != null) info.setMetaDescription(r.getMetaDescription());
        if (r.getMetaKeywords() != null) info.setMetaKeywords(r.getMetaKeywords());
        if (r.getMetaOgImage() != null) info.setMetaOgImage(r.getMetaOgImage());
        if (r.getMetaOgType() != null) info.setMetaOgType(r.getMetaOgType());
        if (r.getMetaOgUrl() != null) info.setMetaOgUrl(r.getMetaOgUrl());
        if (r.getMetaOgSiteName() != null) info.setMetaOgSiteName(r.getMetaOgSiteName());
        if (r.getMetaTwitterCard() != null) info.setMetaTwitterCard(r.getMetaTwitterCard());
        if (r.getMetaTwitterTitle() != null) info.setMetaTwitterTitle(r.getMetaTwitterTitle());
        if (r.getMetaTwitterDescription() != null) info.setMetaTwitterDescription(r.getMetaTwitterDescription());
        if (r.getMetaTwitterImage() != null) info.setMetaTwitterImage(r.getMetaTwitterImage());
    }

    private SystemInfoDto toDto(SystemInfo info, AppRuntimeInfo runtime) {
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
                .applicationName(runtime.getApplicationName())
                .version(runtime.getVersion())
                .environment(runtime.getEnvironment())
                .javaVersion(runtime.getJavaVersion())
                .startTime(runtime.getStartTime())
                .build();
    }
}
