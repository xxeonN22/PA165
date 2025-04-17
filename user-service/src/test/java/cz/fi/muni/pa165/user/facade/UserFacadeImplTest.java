package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.data.model.User;
import cz.fi.muni.pa165.user.mappers.UserMapper;
import cz.fi.muni.pa165.user.service.UserService;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserFacadeImplTest {

    @Mock
    private UserService userService;

    @Mock
    private UserMapper mapper;

    @InjectMocks
    private UserFacadeImpl userFacade;

    private User user;

    @BeforeEach
    void setup() {
        this.user = TestDataFactory.createUserEntity();
    }

    @Test
    void register_validRequest_returnsUserResponseDto() {
        UserRegisterRequestDto requestDto = TestDataFactory.createUserRegisterRequestDto();
        UserResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        when(userService.register(any(User.class))).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(expectedResponse);

        UserResponseDto result = userFacade.register(requestDto);

        assertThat(result).isEqualTo(expectedResponse);
        verify(userService).register(any(User.class));
        verify(mapper).toDto(user);
    }

    @Test
    void authenticate_validCredentials_returnsTrue() {
        UserLoginRequestDto loginDto = TestDataFactory.createUserLoginDto();

        when(userService.authenticate(loginDto.getEmail(), loginDto.getPassword())).thenReturn(user);

        UserLoginResponseDto result = userFacade.authenticate(loginDto);

        assertThat(result).isNotNull().extracting(UserLoginResponseDto::getUserName).isEqualTo(user.getUserName());
        verify(userService).authenticate(loginDto.getEmail(), loginDto.getPassword());
    }

    @Test
    void getById_userExists_returnsUserResponseDto() {
        UserResponseDto dto = TestDataFactory.createUserResponseDto();

        when(userService.findById(user.getId())).thenReturn(user);
        when(mapper.toDto(user)).thenReturn(dto);

        UserResponseDto result = userFacade.getById(user.getId());

        assertThat(result).isEqualTo(dto);
        verify(userService).findById(user.getId());
        verify(mapper).toDto(user);
    }

    @Test
    void update_validRequest_updatesUserAndReturnsDto() {
        Long userId = TestDataFactory.DEFAULT_ID;

        UserUpdateRequestDto updateDto = TestDataFactory.createUpdateUserRequestDto();
        User updatedUser = user;
        updatedUser.setId(userId);
        updatedUser.setFirstName("Johnny");

        UserResponseDto updatedResponse = TestDataFactory.createUserResponseDto();
        updatedResponse.setFirstName("Johnny");

        when(mapper.toEntity(updateDto)).thenReturn(updatedUser);
        when(userService.update(userId, updatedUser)).thenReturn(updatedUser);
        when(mapper.toDto(updatedUser)).thenReturn(updatedResponse);

        UserResponseDto result = userFacade.update(userId, updateDto);

        assertThat(result).isEqualTo(updatedResponse);
        verify(mapper).toEntity(updateDto);
        verify(userService).update(userId, updatedUser);
        verify(mapper).toDto(updatedUser);
    }
}