package com.example.admin.infrastructure.persistence.user;

import com.example.admin.domain.model.User;
import com.example.admin.domain.model.UserPassword;
import com.example.admin.domain.port.out.UserPasswordRepositoryPort;
import com.example.admin.domain.port.out.UserRepositoryPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeder entity User (và UserPassword): tạo user mặc định khi gọi {@link #seed()}.
 * Chỉ chạm aggregate User; được gọi bởi orchestrator (AdminDataLoader) khi profile dev.
 */
@Component
public class UserDataLoader {

    private static final String SEED_ADMIN_USERNAME = "admin";
    private static final String SEED_ADMIN_PASSWORD = "Admin@123";
    private static final String SEED_DEV_USERNAME = "dev";
    private static final String SEED_DEV_PASSWORD = "Dev@123";

    private final UserRepositoryPort userRepository;
    private final UserPasswordRepositoryPort userPasswordRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDataLoader(UserRepositoryPort userRepository,
                          UserPasswordRepositoryPort userPasswordRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userPasswordRepository = userPasswordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Gọi khi khởi động (từ orchestrator) để seed user mặc định. Hoạt động với cả H2 và PostgreSQL. */
    public void seed() {
        seedUserIfAbsent(SEED_ADMIN_USERNAME, SEED_ADMIN_PASSWORD, "admin@example.com", "ADMIN");
        seedUserIfAbsent(SEED_DEV_USERNAME, SEED_DEV_PASSWORD, "dev@example.com", "DEV");
    }

    private void seedUserIfAbsent(String username, String plainPassword, String email, String role) {
        var existingUser = userRepository.findByUsername(username);
        User user;
        if (existingUser.isEmpty()) {
            user = userRepository.save(User.builder()
                    .username(username)
                    .email(email)
                    .active(true)
                    .role(role)
                    .changePassword(false)
                    .build());
        } else {
            user = existingUser.get();
            if (userPasswordRepository.findCurrentByUserId(user.getId()).isPresent()) {
                return;
            }
        }
        String hash = passwordEncoder.encode(plainPassword);
        userPasswordRepository.save(UserPassword.builder()
                .userId(user.getId())
                .passwordHash(hash)
                .current(true)
                .build());
    }
}
