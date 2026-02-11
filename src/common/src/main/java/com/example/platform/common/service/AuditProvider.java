package com.example.platform.common.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service dùng chung: cung cấp username hiện tại cho audit (createdBy, updatedBy).
 */
@Service
public class AuditProvider {

    /**
     * Username từ SecurityContext, hoặc "system" nếu chưa đăng nhập.
     */
    public String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() != null) {
            return auth.getName();
        }
        return "system";
    }
}
