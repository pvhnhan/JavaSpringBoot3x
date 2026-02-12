package com.example.admin.domain.model;

import com.example.platform.common.domain.AbstractBaseDomain;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Domain - cấu hình chung (key-value).
 * Thuộc tính chung kế thừa AbstractBaseDomain.
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class SystemConfig extends AbstractBaseDomain {

    private String configKey;
    private String configValue;
    private String description;
}
