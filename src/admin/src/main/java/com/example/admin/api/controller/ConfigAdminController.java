package com.example.admin.api.controller;

import com.example.admin.application.dto.systemconfig.SystemConfigDto;
import com.example.admin.application.usecase.ConfigManagementUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API - Quản trị cấu hình chung.
 */
@Tag(name = "Config Admin", description = "Cấu hình chung (key-value)")
@RestController
@RequestMapping("/api/v1/admin/configs")
public class ConfigAdminController {

    private final ConfigManagementUseCase configManagementUseCase;

    public ConfigAdminController(ConfigManagementUseCase configManagementUseCase) {
        this.configManagementUseCase = configManagementUseCase;
    }

    @Operation(summary = "Danh sách tất cả cấu hình")
    @GetMapping
    public ResponseEntity<List<SystemConfigDto>> listAll() {
        return ResponseEntity.ok(configManagementUseCase.listAll());
    }

    @Operation(summary = "Lấy cấu hình theo key")
    @GetMapping("/{key}")
    public ResponseEntity<SystemConfigDto> getByKey(@PathVariable String key) {
        SystemConfigDto dto = configManagementUseCase.getByKey(key);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Thiết lập cấu hình (tạo hoặc cập nhật)")
    @PutMapping("/{key}")
    public ResponseEntity<SystemConfigDto> set(
            @PathVariable String key,
            @RequestBody Map<String, String> body) {
        String value = body.get("value");
        String description = body.get("description");
        SystemConfigDto dto = configManagementUseCase.set(key, value != null ? value : "", description);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Xóa cấu hình theo key")
    @DeleteMapping("/{key}")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        if (!configManagementUseCase.deleteByKey(key)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
