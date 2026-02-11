package com.example.admin.application.usecase;

import com.example.platform.common.dto.page.PageResultDto;
import com.example.admin.application.dto.userprofile.UserProfileCreateUpdateRequest;
import com.example.admin.application.dto.userprofile.UserProfileDto;
import com.example.admin.domain.model.UserProfile;
import com.example.admin.domain.port.out.UserProfileRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case - quản trị người dùng (list, get, create, update, delete).
 */
@Service
public class UserManagementUseCase {

    private final UserProfileRepositoryPort userProfileRepository;

    public UserManagementUseCase(UserProfileRepositoryPort userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    public PageResultDto<UserProfileDto> listUsers(int page, int size) {
        var list = userProfileRepository.findAll(page, size);
        long total = userProfileRepository.count();
        int totalPages = (int) Math.ceil((double) total / size);
        var items = list.stream().map(this::toDto).toList();
        return PageResultDto.<UserProfileDto>builder()
                .items(items)
                .page(page)
                .size(size)
                .totalElements(total)
                .totalPages(totalPages)
                .build();
    }

    public UserProfileDto getById(Long id) {
        return userProfileRepository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    public UserProfileDto create(UserProfileCreateUpdateRequest request) {
        if (userProfileRepository.findByUsername(request.getUsername()).isPresent()) {
            return null; // conflict
        }
        UserProfile profile = UserProfile.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .active(request.getActive() != null ? request.getActive() : true)
                .role(request.getRole())
                .build();
        UserProfile saved = userProfileRepository.save(profile);
        return toDto(saved);
    }

    public UserProfileDto update(Long id, UserProfileCreateUpdateRequest request) {
        UserProfile existing = userProfileRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setEmail(request.getEmail());
        existing.setActive(request.getActive() != null ? request.getActive() : existing.isActive());
        existing.setRole(request.getRole());
        UserProfile saved = userProfileRepository.save(existing);
        return toDto(saved);
    }

    public boolean deleteById(Long id) {
        if (userProfileRepository.findById(id).isEmpty()) return false;
        userProfileRepository.deleteById(id);
        return true;
    }

    private UserProfileDto toDto(UserProfile p) {
        return UserProfileDto.builder()
                .id(p.getId())
                .username(p.getUsername())
                .email(p.getEmail())
                .active(p.isActive())
                .role(p.getRole())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
