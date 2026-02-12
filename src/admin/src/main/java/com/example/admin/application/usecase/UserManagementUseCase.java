package com.example.admin.application.usecase;

import com.example.platform.common.dto.page.PageResultDto;
import com.example.admin.application.dto.user.UserCreateUpdateRequest;
import com.example.admin.application.dto.user.UserDto;
import com.example.admin.application.mapper.UserDtoMapper;
import com.example.admin.domain.model.User;
import com.example.admin.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case - quản trị người dùng (list, get, create, update, delete).
 */
@Service
public class UserManagementUseCase {

    private final UserRepositoryPort userRepository;
    private final UserDtoMapper userDtoMapper;

    public UserManagementUseCase(UserRepositoryPort userRepository, UserDtoMapper userDtoMapper) {
        this.userRepository = userRepository;
        this.userDtoMapper = userDtoMapper;
    }

    public PageResultDto<UserDto> listUsers(int page, int size) {
        var list = userRepository.findAll(page, size);
        long total = userRepository.count();
        int totalPages = (int) Math.ceil((double) total / size);
        var items = list.stream().map(userDtoMapper::toDto).toList();
        return PageResultDto.<UserDto>builder()
                .items(items)
                .page(page)
                .size(size)
                .totalElements(total)
                .totalPages(totalPages)
                .build();
    }

    public UserDto getById(Long id) {
        return userRepository.findById(id)
                .map(userDtoMapper::toDto)
                .orElse(null);
    }

    public UserDto create(UserCreateUpdateRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return null; // conflict
        }
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .active(request.getActive() != null ? request.getActive() : true)
                .role(request.getRole())
                .changePassword(false)
                .build();
        User saved = userRepository.save(user);
        return userDtoMapper.toDto(saved);
    }

    public UserDto update(Long id, UserCreateUpdateRequest request) {
        User existing = userRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setEmail(request.getEmail());
        existing.setActive(request.getActive() != null ? request.getActive() : existing.isActive());
        existing.setRole(request.getRole());
        User saved = userRepository.save(existing);
        return userDtoMapper.toDto(saved);
    }

    public boolean deleteById(Long id) {
        if (userRepository.findById(id).isEmpty()) return false;
        userRepository.deleteById(id);
        return true;
    }
}
