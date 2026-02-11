package com.example.platform.common.extension;

/**
 * Tiện ích mở rộng cho String (dùng chung). Có thể bổ sung method static theo nhu cầu.
 */
public final class StringExtensions {

    private StringExtensions() {
    }

    /**
     * Trả về chuỗi không null; nếu null thì trả về chuỗi rỗng.
     */
    public static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    /**
     * Kiểm tra chuỗi null hoặc rỗng/whitespace.
     */
    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
