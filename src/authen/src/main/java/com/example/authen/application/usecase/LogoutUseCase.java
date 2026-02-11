package com.example.authen.application.usecase;

import com.example.authen.domain.port.out.TokenStorePort;
import org.springframework.stereotype.Service;

/**
 * Use case: Logout - invalidate token (e.g. add to blacklist).
 */
@Service
public class LogoutUseCase {

    private final TokenStorePort tokenStore;

    public LogoutUseCase(TokenStorePort tokenStore) {
        this.tokenStore = tokenStore;
    }

    /**
     * Invalidate the given token so it can no longer be used.
     *
     * @param token JWT or session token
     */
    public void execute(String token) {
        if (token != null && !token.isBlank()) {
            tokenStore.invalidate(token);
        }
    }
}
