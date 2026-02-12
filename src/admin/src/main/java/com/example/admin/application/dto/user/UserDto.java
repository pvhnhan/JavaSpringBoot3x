package com.example.admin.application.dto.user;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;
    private String username;
    private String email;
    private Boolean active;
    private String role;
    private Boolean changePassword;
    private Instant createdAt;
    private Instant updatedAt;
}
