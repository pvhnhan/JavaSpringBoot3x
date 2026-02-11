package com.example.authen.infrastructure.security;

import com.example.authen.domain.model.SessionToken;
import com.example.authen.domain.port.out.TokenGeneratorPort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Adapter: JWT implementation of TokenGeneratorPort.
 * Đọc config từ application.yml → app.jwt.secret, app.jwt.expiration-seconds.
 */
@Component
public class JwtTokenGeneratorAdapter implements TokenGeneratorPort {

    /** application.yml → app.jwt.secret */
    @Value("${app.jwt.secret:default-secret-key-min-256-bits-for-hs256-please-change-in-production}")
    private String secret;

    /** application.yml → app.jwt.expiration-seconds */
    @Value("${app.jwt.expiration-seconds:86400}")
    private long expirationSeconds;

    @Override
    public SessionToken generate(String username) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();
        Instant expires = now.plusSeconds(expirationSeconds);
        String token = Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expires))
                .signWith(key)
                .compact();
        return new SessionToken(token, username, expires);
    }

    @Override
    public boolean validate(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }
}
