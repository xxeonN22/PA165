package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.mappers.UserMapper;
import cz.fi.muni.pa165.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserFacadeImpl implements UserFacade {

    private final UserService userService;
    private final UserMapper mapper;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public UserFacadeImpl(UserService userService, UserMapper mapper) {
        this.userService = userService;
        this.mapper = mapper;
    }

    @Override
    public UserResponseDto register(UserDto dto) {
        User user = mapper.toEntity(dto);
        return mapper.toDto(userService.register(user));
    }

    @Override
    public boolean authenticate(UserLoginDto dto) {
        return userService.authenticate(dto.getEmail(), dto.getPassword());
    }

    @Override
    public UserResponseDto getById(UUID id) {
        return mapper.toDto(userService.findById(id));
    }

    @Override
    public UserResponseDto update(UUID id, UserDto dto) {
        User user = mapper.toEntity(dto);
        user.setId(id);
        return mapper.toDto(userService.update(id, user));
    }
}