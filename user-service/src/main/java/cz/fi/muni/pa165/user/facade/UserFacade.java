package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;

import java.util.UUID;

public interface UserFacade {
    UserResponseDto register(UserDto dto);

    boolean authenticate(UserLoginDto dto);

    UserResponseDto getById(UUID id);

    UserResponseDto update(UUID id, UserDto dto);
}