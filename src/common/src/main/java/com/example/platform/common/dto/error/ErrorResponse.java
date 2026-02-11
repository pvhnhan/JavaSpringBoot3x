package com.example.platform.common.dto.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

/**
 * DTO - body lỗi API thống nhất (dùng chung các module).
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final Instant timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final String requestId;
    private final List<FieldErrorDto> errors;

    @Getter
    @Builder
    public static class FieldErrorDto {
        private final String field;
        private final String message;
    }
}
