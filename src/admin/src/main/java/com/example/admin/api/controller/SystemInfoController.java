package com.example.admin.api.controller;

import com.example.admin.application.dto.systeminfo.SystemInfoDto;
import com.example.admin.application.dto.systeminfo.SystemInfoUpdateRequest;
import com.example.admin.application.usecase.SystemInfoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API - Thông tin hệ thống: tên, hiển thị, slogan, logo, website, API, liên hệ, meta SEO.
 */
@Tag(name = "System Info", description = "Thông tin hệ thống (tên, logo, liên hệ, meta SEO)")
@RestController
@RequestMapping("/api/v1/admin/system")
public class SystemInfoController {

    private final SystemInfoUseCase systemInfoUseCase;

    public SystemInfoController(SystemInfoUseCase systemInfoUseCase) {
        this.systemInfoUseCase = systemInfoUseCase;
    }

    @Operation(summary = "Lấy thông tin hệ thống (tên, slogan, logo, website, API, liên hệ, meta SEO, runtime)")
    @GetMapping("/info")
    public ResponseEntity<SystemInfoDto> getInfo() {
        return ResponseEntity.ok(systemInfoUseCase.get());
    }

    @Operation(summary = "Cập nhật thông tin hệ thống")
    @PutMapping("/info")
    public ResponseEntity<SystemInfoDto> updateInfo(@Valid @RequestBody SystemInfoUpdateRequest request) {
        return ResponseEntity.ok(systemInfoUseCase.update(request));
    }
}
