package com.example.admin.application.dto.userprofile;

import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDto {

    private Long id;
    private String username;
    private String email;
    private Boolean active;
    private String role;
    private Instant createdAt;
    private Instant updatedAt;
}
