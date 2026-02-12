package com.example.admin.domain.model;

import com.example.platform.common.domain.AbstractBaseDomain;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * Domain - bản ghi OTP gửi cho người dùng (đăng nhập, đổi mật khẩu).
 * Thuộc tính chung kế thừa AbstractBaseDomain.
 * Thời gian hết hạn (expiresAt) tính theo cấu hình otp_login / otp_change_password (phút) trong system config.
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class OtpRecord extends AbstractBaseDomain {

    private Long userId;
    /** Loại chức năng: LOGIN, CHANGE_PASSWORD (tương ứng config key otp_login, otp_change_password). */
    private String otpType;
    private String otpValue;
    private Instant expiresAt;
    private boolean used;
}
