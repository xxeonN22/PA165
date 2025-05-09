package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.exceptions.UnauthorizedException;
import cz.fi.muni.pa165.rest.exceptionhandling.CustomRestGlobalExceptionHandler;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.config.SecurityConfig;
import cz.fi.muni.pa165.user.facade.UserFacade;
import cz.fi.muni.pa165.user.util.ObjectConverter;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UserController.class, AuthController.class})
@Import({CustomRestGlobalExceptionHandler.class})
@AutoConfigureMockMvc(addFilters = false)
class UserControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserFacade userFacade;

    private final Long userId = TestDataFactory.DEFAULT_ID;

    @Test
    void getUser_userExists_returnsUserResponseDto() throws Exception {
        UserResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.getById(userId)).thenReturn(expectedResponse);

        String json = mockMvc.perform(get("/users/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<UserResponseDto> actual = ObjectConverter.convertJsonToObject(json,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });

        assertThat(actual.getData()).isEqualTo(expectedResponse);
    }

    @Test
    void getUser_userNotFound_returnsNotFound() throws Exception {
        Mockito.when(userFacade.getById(userId))
                .thenThrow(new ResourceNotFoundException("User with ID " + userId + " not found."));

        mockMvc.perform(get("/users/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User with ID " + userId + " not found."))
                .andExpect(jsonPath("$.path").value("/users/" + userId));
    }

    @Test
    @WithMockUser(authorities = {"SCOPE_test_1"})
    void register_validRequest_returnsCreatedUser() throws Exception {
        UserRegisterRequestDto request = TestDataFactory.createUserRegisterRequestDto();
        UserResponseDto response = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.register(any())).thenReturn(response);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        String resultJson = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<UserResponseDto> actual = ObjectConverter.convertJsonToObject(resultJson,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });
        assertThat(actual.getData()).isEqualTo(response);
    }

    @Test
    void login_validCredentials_returnsSuccessResponse() throws Exception {
        UserLoginRequestDto request = TestDataFactory.createUserLoginDto();
        UserLoginResponseDto expectedResponse = new UserLoginResponseDto("Login successful", "johndoe");

        Mockito.when(userFacade.authenticate(any())).thenReturn(expectedResponse);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        String responseJson = mockMvc.perform(post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<UserLoginResponseDto> response = ObjectConverter.convertJsonToObject(responseJson,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });

        assertThat(response.getMessage()).isEqualTo("Login successful");
        assertThat(response.getData().getUserName()).isEqualTo("johndoe");
    }

    @Test
    void login_invalidCredentials_returnsUnauthorized() throws Exception {
        UserLoginRequestDto request = TestDataFactory.createUserLoginDto();

        Mockito.when(userFacade.authenticate(any()))
                .thenThrow(new UnauthorizedException("Invalid email or password"));

        String requestJson = ObjectConverter.convertObjectToJson(request);

        mockMvc.perform(post("/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"))
                .andExpect(jsonPath("$.statusCode").value(401));
    }

    @Test
    void update_validRequest_returnsUpdatedUser() throws Exception {
        UserUpdateRequestDto request = TestDataFactory.createUpdateUserRequestDto();
        UserResponseDto updatedResponse = TestDataFactory.createUserResponseDto();
        updatedResponse.setFirstName("Johnny");

        Mockito.when(userFacade.update(eq(userId), any(UserUpdateRequestDto.class))).thenReturn(updatedResponse);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        String responseJson = mockMvc.perform(put("/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<UserResponseDto> result = ObjectConverter.convertJsonToObject(responseJson,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });

        assertThat(result.getData().getFirstName()).isEqualTo("Johnny");
    }

    @Test
    void deleteUser_userExists_returnsNoContent() throws Exception {
        Mockito.doNothing().when(userFacade).delete(userId);

        mockMvc.perform(delete("/users/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        Mockito.verify(userFacade, Mockito.times(1)).delete(userId);
    }

    @Test
    void deleteUser_userNotFound_returnsNotFound() throws Exception {
        Long nonExistentUserId = 9999L;

        Mockito.doThrow(new ResourceNotFoundException("User with ID " + nonExistentUserId + " was not found."))
                .when(userFacade).delete(nonExistentUserId);

        mockMvc.perform(delete("/users/{userId}", nonExistentUserId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User with ID " + nonExistentUserId + " was not found."))
                .andExpect(jsonPath("$.path").value("/users/" + nonExistentUserId));

        Mockito.verify(userFacade, Mockito.times(1)).delete(nonExistentUserId);
    }

    @Test
    void registerUser_emailOrUserNameAlreadyExists_returnsConflict() throws Exception {
        UserRegisterRequestDto registerRequest = TestDataFactory.createUserRegisterRequestDto();

        Mockito.when(userFacade.register(Mockito.any(UserRegisterRequestDto.class)))
                .thenThrow(new ConflictException("User with email or username already exists"));

        String requestJson = ObjectConverter.convertObjectToJson(registerRequest);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CONFLICT.value()))
                .andExpect(jsonPath("$.message").value("User with email or username already exists"));

        Mockito.verify(userFacade, Mockito.times(1)).register(Mockito.any(UserRegisterRequestDto.class));
    }
}