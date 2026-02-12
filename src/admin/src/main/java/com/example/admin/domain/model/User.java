package com.example.admin.domain.model;

import com.example.platform.common.domain.AbstractBaseDomain;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Domain - thông tin người dùng dùng cho quản trị.
 * Thuộc tính chung (id, audit, deleted) kế thừa AbstractBaseDomain.
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class User extends AbstractBaseDomain {

    private String username;
    private String email;
    private boolean active;
    private String role;
    /** true = đã đổi mật khẩu, false = chưa đổi. */
    private boolean changePassword;
}
