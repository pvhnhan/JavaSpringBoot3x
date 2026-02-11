package com.example.authen.infrastructure.persistence.common;

import com.example.authen.domain.model.User;
import com.example.authen.domain.port.out.PasswordEncoderPort;
import com.example.authen.domain.port.out.UserRepositoryPort;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Loads demo user for development (dev profile).
 */
@Component
@Profile("dev")
public class DataLoader implements ApplicationRunner {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public DataLoader(UserRepositoryPort userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.findByUsername("demo").isEmpty()) {
            User user = new User();
            user.setUsername("demo");
            user.setPasswordHash(passwordEncoder.encode("demo123"));
            user.setEmail("demo@example.com");
            user.setActive(true);
            userRepository.save(user);
        }
    }
}
