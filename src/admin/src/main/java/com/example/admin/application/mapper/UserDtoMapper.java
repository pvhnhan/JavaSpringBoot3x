package com.example.admin.application.mapper;

import com.example.admin.application.dto.user.UserDto;
import com.example.admin.domain.model.User;
import org.springframework.stereotype.Component;

/**
 * Mapper Domain -> DTO: User -> UserDto.
 */
@Component
public class UserDtoMapper {

    public UserDto toDto(User u) {
        if (u == null) return null;
        return UserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .active(u.isActive())
                .role(u.getRole())
                .changePassword(u.isChangePassword())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}
