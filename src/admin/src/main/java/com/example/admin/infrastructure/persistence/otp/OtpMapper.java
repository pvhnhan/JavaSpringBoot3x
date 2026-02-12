package com.example.admin.infrastructure.persistence.otp;

import com.example.admin.domain.model.OtpRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OtpMapper {

    @Mapping(target = "userId", source = "user.id")
    OtpRecord toDomain(OtpEntity entity);

    @Mapping(target = "user", source = "userId", ignore = true)
    OtpEntity toEntity(OtpRecord domain);
}
