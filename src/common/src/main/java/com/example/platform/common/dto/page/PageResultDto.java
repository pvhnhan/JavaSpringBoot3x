package com.example.platform.common.dto.page;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO - kết quả phân trang (dùng chung các module).
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResultDto<T> {

    private List<T> items;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
