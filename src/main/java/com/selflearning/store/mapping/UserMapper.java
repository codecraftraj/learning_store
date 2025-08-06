package com.selflearning.store.mapping;

import com.selflearning.store.dtos.RegisterNewUser;
import com.selflearning.store.dtos.UpdateUserDetails;
import com.selflearning.store.dtos.UserDto;
import com.selflearning.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    UserDto toDto(User user);
    User toEntity(RegisterNewUser registerNewUser);
    User UpdateUser(UpdateUserDetails updateUserDetails, @MappingTarget User user);
}
