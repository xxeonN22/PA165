package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.model.Manager;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.data.model.User;
import cz.fi.muni.pa165.user.mappers.UserMapper;
import cz.fi.muni.pa165.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

        Manager manager = Manager.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .userName(dto.getUserName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .build();

        User saved = userService.register(manager);

        UserResponseDto response = mapper.toDto(saved);
        log.debug("[UserFacade] - Successfully registered user with id: {}", response.getId());
        return response;
    }

    @Override
    public UserLoginResponseDto authenticate(UserLoginRequestDto dto) {
        log.info("[UserFacade] - Authenticating user with email: {}", dto.getEmail());
        User user = userService.authenticate(dto.getEmail(), dto.getPassword());
        log.debug("[UserFacade] - Authentication successful for email: {}", user.getEmail());
        return new UserLoginResponseDto("Login successful", user.getUserName());
    }


    @Override
    public UserResponseDto getById(Long id) {
        log.info("[UserFacade] - Fetching user by id: {}", id);
        return mapper.toDto(userService.findById(id));
    }

    @Override
    public UserResponseDto update(Long id, UserUpdateRequestDto dto) {
        log.info("[UserFacade] - Updating user with id: {}", id);
        User user = mapper.toEntity(dto);
        user.setId(id);
        UserResponseDto updated = mapper.toDto(userService.update(id, user));
        log.debug("[UserFacade] - Successfully updated user with id: {}", updated.getId());
        return updated;
    }

    @Override
    public void delete(Long id) {
        log.info("[UserFacade] - Deleting user with id: {}", id);
        userService.delete(id);
        log.debug("[UserFacade] - Successfully soft-deleted user with id: {}", id);
    }
}