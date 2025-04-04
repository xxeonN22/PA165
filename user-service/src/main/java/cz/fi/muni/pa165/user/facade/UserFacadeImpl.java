package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.mappers.UserMapper;
import cz.fi.muni.pa165.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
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
    public UserResponseDto register(UserRegisterRequestDto dto) {
        log.info("[UserFacade] - Registering user with email: {}", dto.getEmail());
        User user = mapper.toEntity(dto);
        UserResponseDto response = mapper.toDto(userService.register(user));
        log.debug("[UserFacade] - Successfully registered user with id: {}", response.getId());
        return response;
    }

    @Override
    public boolean authenticate(UserLoginRequestDto dto) {
        log.info("[UserFacade] - Authenticating user with email: {}", dto.getEmail());
        boolean authenticated = userService.authenticate(dto.getEmail(), dto.getPassword());
        if (authenticated) {
            log.debug("[UserFacade] - Authentication successful for email: {}", dto.getEmail());
        } else {
            log.warn("[UserFacade] - Authentication failed for email: {}", dto.getEmail());
        }
        return authenticated;
    }

    @Override
    public UserResponseDto getById(UUID id) {
        log.info("[UserFacade] - Fetching user by id: {}", id);
        return mapper.toDto(userService.findById(id));
    }

    @Override
    public UserResponseDto update(UUID id, UserUpdateRequestDto dto) {
        log.info("[UserFacade] - Updating user with id: {}", id);
        User user = mapper.toEntity(dto);
        user.setId(id);
        UserResponseDto updated = mapper.toDto(userService.update(id, user));
        log.debug("[UserFacade] - Successfully updated user with id: {}", updated.getId());
        return updated;
    }
}