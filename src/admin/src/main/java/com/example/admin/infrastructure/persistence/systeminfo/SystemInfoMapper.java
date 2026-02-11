package com.example.admin.infrastructure.persistence.systeminfo;

import com.example.admin.domain.model.SystemInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SystemInfoMapper {

    SystemInfo toDomain(SystemInfoEntity entity);

    SystemInfoEntity toEntity(SystemInfo domain);
}
