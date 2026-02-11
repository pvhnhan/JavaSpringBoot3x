package com.example.admin.infrastructure.persistence.systeminfo;

import com.example.admin.domain.model.SystemInfo;
import com.example.admin.domain.port.out.SystemInfoRepositoryPort;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class SystemInfoDataLoader implements ApplicationRunner {

    private final SystemInfoRepositoryPort systemInfoRepository;

    public SystemInfoDataLoader(SystemInfoRepositoryPort systemInfoRepository) {
        this.systemInfoRepository = systemInfoRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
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
