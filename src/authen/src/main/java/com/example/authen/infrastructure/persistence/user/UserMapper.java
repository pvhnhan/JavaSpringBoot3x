package com.example.authen.infrastructure.persistence.user;

import com.example.authen.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper: UserEntity <-> User (domain).
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    User toDomain(UserEntity entity);

    UserEntity toEntity(User user);
}
