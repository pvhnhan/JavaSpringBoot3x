package com.example.authen.application.mapper;

import com.example.authen.application.dto.auth.LoginResponse;
import com.example.authen.domain.model.SessionToken;
import org.springframework.stereotype.Component;

/**
 * Mapper Domain -> DTO: SessionToken -> LoginResponse.
 */
@Component
public class LoginResponseMapper {

    public LoginResponse toDto(SessionToken session) {
        if (session == null) return null;
        return LoginResponse.builder()
                .token(session.getToken())
                .username(session.getUsername())
                .tokenType("Bearer")
                .expiresAt(session.getExpiresAt())
                .build();
    }
}
