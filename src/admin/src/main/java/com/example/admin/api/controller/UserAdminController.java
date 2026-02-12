package com.example.admin.api.controller;

import com.example.platform.common.dto.page.PageResultDto;
import com.example.admin.application.dto.user.UserCreateUpdateRequest;
import com.example.admin.application.dto.user.UserDto;
import com.example.admin.application.usecase.UserManagementUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API - Quản trị người dùng.
 */
@Tag(name = "User Admin", description = "Quản trị người dùng")
@RestController
@RequestMapping("/api/v1/admin/users")
public class UserAdminController {

    private final UserManagementUseCase userManagementUseCase;

    public UserAdminController(UserManagementUseCase userManagementUseCase) {
        this.userManagementUseCase = userManagementUseCase;
    }

    @Operation(summary = "Danh sách người dùng (phân trang)")
    @GetMapping
    public ResponseEntity<PageResultDto<UserDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (size > 100) size = 100;
        PageResultDto<UserDto> result = userManagementUseCase.listUsers(page, size);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Chi tiết người dùng theo ID")
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable Long id) {
        UserDto dto = userManagementUseCase.getById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Tạo người dùng mới")
    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserCreateUpdateRequest request) {
        UserDto dto = userManagementUseCase.create(request);
        if (dto == null) return ResponseEntity.status(HttpStatus.CONFLICT).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @Operation(summary = "Cập nhật người dùng")
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable Long id,
                                                 @Valid @RequestBody UserCreateUpdateRequest request) {
        UserDto dto = userManagementUseCase.update(id, request);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Xóa người dùng")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!userManagementUseCase.deleteById(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
