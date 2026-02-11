package com.example.admin.infrastructure.persistence.common;

import com.example.admin.domain.model.SystemConfig;
import com.example.admin.domain.model.UserProfile;
import com.example.admin.domain.port.out.SystemConfigRepositoryPort;
import com.example.admin.domain.port.out.UserProfileRepositoryPort;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Dữ liệu mẫu cho môi trường dev.
 */
@Component
@Profile("dev")
public class AdminDataLoader implements ApplicationRunner {

    private final UserProfileRepositoryPort userProfileRepository;
    private final SystemConfigRepositoryPort configRepository;

    public AdminDataLoader(UserProfileRepositoryPort userProfileRepository,
                           SystemConfigRepositoryPort configRepository) {
        this.userProfileRepository = userProfileRepository;
        this.configRepository = configRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userProfileRepository.findByUsername("admin").isEmpty()) {
            userProfileRepository.save(UserProfile.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .active(true)
                    .role("ADMIN")
                    .build());
        }
        if (configRepository.findByKey("app.name").isEmpty()) {
            configRepository.save(SystemConfig.builder()
                    .configKey("app.name")
                    .configValue("Platform Admin")
                    .description("Tên ứng dụng")
                    .build());
        }
    }
}
