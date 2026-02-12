package com.example.admin.infrastructure.persistence.userpassword;

import com.example.admin.domain.model.UserPassword;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserPasswordMapper {

    @Mapping(target = "userId", source = "user.id")
    UserPassword toDomain(UserPasswordEntity entity);

    @Mapping(target = "user", source = "userId", ignore = true)
    UserPasswordEntity toEntity(UserPassword domain);
}
