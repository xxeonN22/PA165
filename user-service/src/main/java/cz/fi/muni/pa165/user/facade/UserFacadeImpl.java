package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.mappers.UserMapper;
import cz.fi.muni.pa165.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserFacadeImpl implements UserFacade {

    private static final Logger log = LoggerFactory.getLogger(UserFacadeImpl.class);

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
        log.info("[UserFacade] - Registering user with email: {}", dto.getEmail());
        User user = mapper.toEntity(dto);
        UserResponseDto response = mapper.toDto(userService.register(user));
        log.debug("[UserFacade] - Successfully registered user with id: {}", response.getId());
        return response;
    }

    @Override
    public boolean authenticate(UserLoginDto dto) {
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
    public UserResponseDto update(UUID id, UserDto dto) {
        log.info("[UserFacade] - Updating user with id: {}", id);
        User user = mapper.toEntity(dto);
        user.setId(id);
        UserResponseDto updated = mapper.toDto(userService.update(id, user));
        log.debug("[UserFacade] - Successfully updated user with id: {}", updated.getId());
        return updated;
    }
}