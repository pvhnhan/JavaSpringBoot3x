package com.example.authen.infrastructure.security;

import com.example.authen.domain.port.out.TokenStorePort;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adapter: in-memory token blacklist (for logout).
 * In production, use Redis or similar for distributed blacklist.
 */
@Component
public class InMemoryTokenStoreAdapter implements TokenStorePort {

    private final Set<String> invalidatedTokens = ConcurrentHashMap.newKeySet();

    @Override
    public void invalidate(String token) {
        invalidatedTokens.add(token);
    }

    @Override
    public boolean isInvalidated(String token) {
        return invalidatedTokens.contains(token);
    }
}
