package com.example.admin.application.dto.userprofile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileCreateUpdateRequest {

    @NotBlank(message = "Username is required")
    @Size(max = 100)
    private String username;

    @Size(max = 255)
    @Email
    private String email;

    private Boolean active = true;

    @Size(max = 50)
    private String role;
}
