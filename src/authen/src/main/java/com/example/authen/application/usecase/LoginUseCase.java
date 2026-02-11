package com.example.authen.application.usecase;

import com.example.authen.domain.model.SessionToken;
import com.example.authen.domain.model.User;
import com.example.authen.domain.port.out.PasswordEncoderPort;
import com.example.authen.domain.port.out.TokenGeneratorPort;
import com.example.authen.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case: Login - validate credentials and return session token.
 */
@Service
public class LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenGeneratorPort tokenGenerator;

    public LoginUseCase(UserRepositoryPort userRepository,
                        PasswordEncoderPort passwordEncoder,
                        TokenGeneratorPort tokenGenerator) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenGenerator = tokenGenerator;
    }

    /**
     * Execute login: find user, verify password, generate token.
     *
     * @param username username
     * @param rawPassword plain password
     * @return SessionToken or null if invalid
     */
    public SessionToken execute(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElse(null);
        if (user == null || !user.isActive()) {
            return null;
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            return null;
        }
        return tokenGenerator.generate(user.getUsername());
    }
}
