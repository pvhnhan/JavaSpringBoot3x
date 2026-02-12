package com.example.admin.infrastructure.persistence.systemconfig;

import com.example.admin.domain.model.SystemConfig;
import com.example.admin.domain.port.out.SystemConfigRepositoryPort;
import org.springframework.stereotype.Component;

/**
 * Seeder entity SystemConfig: tạo config mặc định khi gọi {@link #seed()}.
 * Chỉ chạm aggregate SystemConfig; được gọi bởi orchestrator (AdminDataLoader) khi profile dev.
 */
@Component
public class SystemConfigDataLoader {

    private final SystemConfigRepositoryPort configRepository;

    public SystemConfigDataLoader(SystemConfigRepositoryPort configRepository) {
        this.configRepository = configRepository;
    }

    /** Gọi khi khởi động (từ orchestrator) để seed config mặc định. Hoạt động với cả H2 và PostgreSQL. */
    public void seed() {
        if (configRepository.findByKey("app.name").isEmpty()) {
            configRepository.save(SystemConfig.builder()
                    .configKey("app.name")
                    .configValue("Platform Admin")
                    .description("Tên ứng dụng")
                    .build());
        }
        if (configRepository.findByKey("otp_login").isEmpty()) {
            configRepository.save(SystemConfig.builder()
                    .configKey("otp_login")
                    .configValue("5")
                    .description("Thời gian hiệu lực OTP đăng nhập (phút)")
                    .build());
        }
        if (configRepository.findByKey("otp_change_password").isEmpty()) {
            configRepository.save(SystemConfig.builder()
                    .configKey("otp_change_password")
                    .configValue("5")
                    .description("Thời gian hiệu lực OTP đổi mật khẩu (phút)")
                    .build());
        }
    }
}
