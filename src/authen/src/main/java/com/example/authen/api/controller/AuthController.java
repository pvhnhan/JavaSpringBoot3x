package com.example.authen.api.controller;

import com.example.authen.application.dto.auth.LoginRequest;
import com.example.authen.application.dto.auth.LoginResponse;
import com.example.authen.application.mapper.LoginResponseMapper;
import com.example.authen.application.usecase.LoginUseCase;
import com.example.authen.application.usecase.LogoutUseCase;
import com.example.authen.domain.model.SessionToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API: Login, Logout (authen microservice).
 */
@Tag(name = "Auth", description = "Đăng nhập, Đăng xuất")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final LogoutUseCase logoutUseCase;
    private final LoginResponseMapper loginResponseMapper;

    public AuthController(LoginUseCase loginUseCase, LogoutUseCase logoutUseCase,
                          LoginResponseMapper loginResponseMapper) {
        this.loginUseCase = loginUseCase;
        this.logoutUseCase = logoutUseCase;
        this.loginResponseMapper = loginResponseMapper;
    }

    @Operation(summary = "Đăng nhập", description = "Xác thực username/password và trả về JWT")
    @ApiResponse(responseCode = "200", description = "Thành công, trả về token")
    @ApiResponse(responseCode = "401", description = "Sai tên đăng nhập hoặc mật khẩu")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        SessionToken session = loginUseCase.execute(request.getUsername(), request.getPassword());
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        LoginResponse response = loginResponseMapper.toDto(session);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Đăng xuất", description = "Thu hồi token (đưa vào blacklist)")
    @ApiResponse(responseCode = "204", description = "Thành công")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
        String bearer = httpRequest.getHeader("Authorization");
        if (bearer != null && bearer.startsWith("Bearer ")) {
            String token = bearer.substring(7);
            logoutUseCase.execute(token);
        }
        return ResponseEntity.noContent().build();
    }
}
