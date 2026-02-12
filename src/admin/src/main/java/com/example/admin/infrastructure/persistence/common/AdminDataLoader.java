package com.example.admin.infrastructure.persistence.common;

import com.example.admin.infrastructure.persistence.systemconfig.SystemConfigDataLoader;
import com.example.admin.infrastructure.persistence.systeminfo.SystemInfoDataLoader;
import com.example.admin.infrastructure.persistence.user.UserDataLoader;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Orchestrator: khi profile {@code dev} active, gọi lần lượt seed của từng entity DataLoader.
 * <p>
 * Mỗi entity có một DataLoader theo tên entity (UserDataLoader, SystemConfigDataLoader, SystemInfoDataLoader);
 * file này là điểm vào duy nhất (ApplicationRunner) và gọi tất cả. Đặt trong {@code persistence.common}
 * vì không gắn một aggregate cụ thể.
 * <p>
 * Chạy đúng với cả H2 (profile {@code dev}) và PostgreSQL (profile {@code dev,postgres}).
 */
@Component
@Profile("dev")
@Order(1)
public class AdminDataLoader implements ApplicationRunner {

    private final UserDataLoader userDataLoader;
    private final SystemConfigDataLoader systemConfigDataLoader;
    private final SystemInfoDataLoader systemInfoDataLoader;

    public AdminDataLoader(UserDataLoader userDataLoader,
                           SystemConfigDataLoader systemConfigDataLoader,
                           SystemInfoDataLoader systemInfoDataLoader) {
        this.userDataLoader = userDataLoader;
        this.systemConfigDataLoader = systemConfigDataLoader;
        this.systemInfoDataLoader = systemInfoDataLoader;
    }

    @Override
    public void run(ApplicationArguments args) {
        userDataLoader.seed();
        systemConfigDataLoader.seed();
        systemInfoDataLoader.seed();
    }
}
