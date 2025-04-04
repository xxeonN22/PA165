package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.model.User;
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

    @Test
    void register_validRequest_returnsUserResponseDto() {
        UserRegisterRequestDto requestDto = TestDataFactory.createUserRegisterRequestDto();
        User userEntity = TestDataFactory.createUserEntity();
        UserResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        when(mapper.toEntity(requestDto)).thenReturn(userEntity);
        when(userService.register(userEntity)).thenReturn(userEntity);
        when(mapper.toDto(userEntity)).thenReturn(expectedResponse);

        UserResponseDto result = userFacade.register(requestDto);

        assertThat(result).isEqualTo(expectedResponse);
        verify(mapper).toEntity(requestDto);
        verify(userService).register(userEntity);
        verify(mapper).toDto(userEntity);
    }

    @Test
    void authenticate_validCredentials_returnsTrue() {
        UserLoginRequestDto loginDto = TestDataFactory.createUserLoginDto();

        when(userService.authenticate(loginDto.getEmail(), loginDto.getPassword())).thenReturn(true);

        boolean result = userFacade.authenticate(loginDto);

        assertThat(result).isTrue();
        verify(userService).authenticate(loginDto.getEmail(), loginDto.getPassword());
    }

    @Test
    void getById_userExists_returnsUserResponseDto() {
        User user = TestDataFactory.createUserEntity();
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
        UUID userId = TestDataFactory.DEFAULT_ID;
        UserUpdateRequestDto updateDto = TestDataFactory.createUpdateUserRequestDto();
        User updatedUser = TestDataFactory.createUserEntity();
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