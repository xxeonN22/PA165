package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.exceptions.UnauthorizedException;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.facade.UserFacade;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private final Long userId = TestDataFactory.DEFAULT_ID;
    @Mock
    private UserFacade userFacade;
    @InjectMocks
    private UserController userController;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_validRequest_returnsCreatedUser() {
        UserRegisterRequestDto registerRequest = TestDataFactory.createUserRegisterRequestDto();
        UserResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.register(registerRequest)).thenReturn(expectedResponse);

        ResponseEntity<ApiResponseDto<UserResponseDto>> response = userController.register(registerRequest);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expectedResponse);

        Mockito.verify(userFacade, Mockito.times(1)).register(registerRequest);
    }

    @Test
    void login_validCredentials_returnsLoginResponse() {
        UserLoginRequestDto loginRequest = TestDataFactory.createUserLoginDto();

        UserLoginResponseDto expectedResponse = TestDataFactory.createUserLoginResponseDto();

        Mockito.when(userFacade.authenticate(loginRequest)).thenReturn(expectedResponse);

        ResponseEntity<ApiResponseDto<UserLoginResponseDto>> response = authController.login(loginRequest);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expectedResponse);

        Mockito.verify(userFacade, Mockito.times(1)).authenticate(loginRequest);
    }

    @Test
    void getUser_existingId_returnsUser() {
        UserResponseDto expectedUser = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.getById(userId)).thenReturn(expectedUser);

        ResponseEntity<ApiResponseDto<UserResponseDto>> response = userController.getUser(userId);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expectedUser);

        Mockito.verify(userFacade, Mockito.times(1)).getById(userId);
    }

    @Test
    void update_validRequest_returnsUpdatedUser() {
        UserUpdateRequestDto updateRequest = TestDataFactory.createUpdateUserRequestDto();
        UserResponseDto updatedUser = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.update(userId, updateRequest)).thenReturn(updatedUser);

        ResponseEntity<ApiResponseDto<UserResponseDto>> response = userController.update(userId, updateRequest);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(updatedUser);

        Mockito.verify(userFacade, Mockito.times(1)).update(userId, updateRequest);
    }

    @Test
    void login_invalidCredentials_throwsUnauthorizedException() {
        UserLoginRequestDto loginRequest = TestDataFactory.createUserLoginDto();

        Mockito.when(userFacade.authenticate(loginRequest)).thenThrow(new UnauthorizedException("Invalid credentials"));

        assertThatThrownBy(() -> authController.login(loginRequest))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Invalid credentials");

        Mockito.verify(userFacade, Mockito.times(1)).authenticate(loginRequest);
    }

    @Test
    void getUser_nonExistingUser_throwsResourceNotFoundException() {
        Mockito.when(userFacade.getById(userId)).thenThrow(new ResourceNotFoundException("User not found"));

        assertThatThrownBy(() -> userController.getUser(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");

        Mockito.verify(userFacade, Mockito.times(1)).getById(userId);
    }

    @Test
    void update_nonExistingUser_throwsResourceNotFoundException() {
        UserUpdateRequestDto updateRequest = TestDataFactory.createUpdateUserRequestDto();

        Mockito.when(userFacade.update(userId, updateRequest)).thenThrow(new ResourceNotFoundException("User not found"));

        assertThatThrownBy(() -> userController.update(userId, updateRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");

        Mockito.verify(userFacade, Mockito.times(1)).update(userId, updateRequest);
    }

    @Test
    void delete_existingUser_deletesSuccessfully() {
        Mockito.doNothing().when(userFacade).delete(userId);

        ResponseEntity<Void> response = userController.delete(userId);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();

        Mockito.verify(userFacade, Mockito.times(1)).delete(userId);
    }

    @Test
    void delete_nonExistingUser_throwsResourceNotFoundException() {
        Long nonExistentUserId = 9999L;

        Mockito.doThrow(new ResourceNotFoundException("User with ID " + nonExistentUserId + " was not found."))
                .when(userFacade).delete(nonExistentUserId);

        assertThatThrownBy(() -> userController.delete(nonExistentUserId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User with ID " + nonExistentUserId + " was not found.");

        Mockito.verify(userFacade, Mockito.times(1)).delete(nonExistentUserId);
    }

    @Test
    void register_duplicateEmailOrUserName_throwsConflictException() {
        UserRegisterRequestDto registerRequest = TestDataFactory.createUserRegisterRequestDto();

        Mockito.when(userFacade.register(registerRequest))
                .thenThrow(new ConflictException("User with email or username already exists"));

        assertThatThrownBy(() -> userController.register(registerRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("User with email or username already exists");

        Mockito.verify(userFacade, Mockito.times(1)).register(registerRequest);
    }
}