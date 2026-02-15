package com.example.user.adapter.web.mapper;

import com.example.health.api.model.AuthResponse;
import com.example.health.api.model.UserDto;
import com.example.health.domain.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "token", ignore = true) // Token is set manually in controller
    AuthResponse toAuthResponse(User user);

    UserDto toUserDto(User user);
}
