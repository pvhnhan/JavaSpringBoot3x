package com.example.admin.infrastructure.persistence.systemconfig;

import com.example.admin.domain.model.SystemConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SystemConfigMapper {

    SystemConfig toDomain(SystemConfigEntity entity);

    SystemConfigEntity toEntity(SystemConfig domain);
}
