package com.example.admin.domain.model;

import com.example.platform.common.domain.AbstractBaseDomain;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Domain - mật khẩu của người dùng. Mỗi user có duy nhất một mật khẩu hiện tại (isCurrent=true);
 * khi đổi mật khẩu vẫn lưu vết các mật khẩu trước (isCurrent=false).
 * Thuộc tính chung kế thừa AbstractBaseDomain.
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class UserPassword extends AbstractBaseDomain {

    private Long userId;
    private String passwordHash;
    private boolean current;
}
