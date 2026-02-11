package com.example.authen.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

/**
 * Domain value object - session/token info (immutable).
 */
@Getter
@AllArgsConstructor
public class SessionToken {

    private final String token;
    private final String username;
    private final Instant expiresAt;
}
