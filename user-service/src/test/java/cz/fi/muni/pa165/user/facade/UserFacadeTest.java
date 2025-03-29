package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.exceptions.ConflictException;
import cz.fi.muni.pa165.user.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.mappers.UserMapper;
import cz.fi.muni.pa165.user.service.UserService;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserFacadeTest {

    @Mock
    private UserService userService;

    @Mock
    private UserMapper mapper;

    @InjectMocks
    private UserFacadeImpl userFacade;

    @Test
    void register_validInput_returnsUserResponseDto() {
        UserDto dto = TestDataFactory.createUserDto();
        User user = TestDataFactory.createUserEntity();
        UserResponseDto response = TestDataFactory.createUserResponseDto();

        when(mapper.toEntity(dto)).thenReturn(user);
        when(userService.register(user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(response);

        UserResponseDto result = userFacade.register(dto);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void register_duplicateEmail_throwsConflictException() {
        UserDto dto = TestDataFactory.createUserDto();
        User user = TestDataFactory.createUserEntity();

        when(mapper.toEntity(dto)).thenReturn(user);
        when(userService.register(user)).thenThrow(new ConflictException("User already exists"));

        assertThatThrownBy(() -> userFacade.register(dto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("User already exists");
    }

    @Test
    void authenticate_validCredentials_returnsTrue() {
        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail("john.doe@example.com");
        loginDto.setPassword("secret123");

        when(userService.authenticate(loginDto.getEmail(), loginDto.getPassword())).thenReturn(true);

        boolean result = userFacade.authenticate(loginDto);

        assertThat(result).isTrue();
    }

    @Test
    void authenticate_invalidCredentials_returnsFalse() {
        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail("wrong@example.com");
        loginDto.setPassword("wrong");

        when(userService.authenticate(loginDto.getEmail(), loginDto.getPassword())).thenReturn(false);

        boolean result = userFacade.authenticate(loginDto);

        assertThat(result).isFalse();
    }

    @Test
    void getById_existingUser_returnsDto() {
        User user = TestDataFactory.createUserEntity();
        UserResponseDto responseDto = TestDataFactory.createUserResponseDto();

        when(userService.findById(user.getId())).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(responseDto);

        UserResponseDto result = userFacade.getById(user.getId());

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void getById_userNotFound_throwsException() {
        UUID id = UUID.randomUUID();

        when(userService.findById(id)).thenThrow(new ResourceNotFoundException("User not found"));

        assertThatThrownBy(() -> userFacade.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void update_validInput_returnsUpdatedDto() {
        UUID id = TestDataFactory.DEFAULT_ID;
        UserDto userDto = TestDataFactory.createUserDto();
        User user = TestDataFactory.createUserEntity();
        UserResponseDto responseDto = TestDataFactory.createUserResponseDto();

        when(mapper.toEntity(userDto)).thenReturn(user);
        when(userService.update(id, user)).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(responseDto);

        UserResponseDto result = userFacade.update(id, userDto);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void update_userNotFound_throwsException() {
        UUID id = TestDataFactory.DEFAULT_ID;
        UserDto userDto = TestDataFactory.createUserDto();
        User user = TestDataFactory.createUserEntity();

        when(mapper.toEntity(userDto)).thenReturn(user);
        when(userService.update(id, user)).thenThrow(new ResourceNotFoundException("User not found"));

        assertThatThrownBy(() -> userFacade.update(id, userDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }
}