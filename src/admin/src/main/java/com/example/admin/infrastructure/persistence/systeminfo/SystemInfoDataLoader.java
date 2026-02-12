package com.example.admin.infrastructure.persistence.systeminfo;

import com.example.admin.domain.model.SystemInfo;
import com.example.admin.domain.port.out.SystemInfoRepositoryPort;
import org.springframework.stereotype.Component;

/**
 * Seeder entity SystemInfo: tạo bản ghi mặc định khi gọi {@link #seed()}.
 * Chỉ chạm aggregate SystemInfo; được gọi bởi orchestrator (AdminDataLoader) khi profile dev.
 */
@Component
public class SystemInfoDataLoader {

    private final SystemInfoRepositoryPort systemInfoRepository;

    public SystemInfoDataLoader(SystemInfoRepositoryPort systemInfoRepository) {
        this.systemInfoRepository = systemInfoRepository;
    }

    /** Gọi khi khởi động (từ orchestrator) để seed system info mặc định. Hoạt động với cả H2 và PostgreSQL. */
    public void seed() {
        if (systemInfoRepository.find().isPresent()) return;
        systemInfoRepository.save(SystemInfo.builder()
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
                .build());
    }
}
