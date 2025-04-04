package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.facade.UserFacade;
import cz.fi.muni.pa165.user.util.ObjectConverter;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UserController.class})
class UserControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserFacade userFacade;


    @Test
    void getUser_userExists_returnsUserResponseDto() throws Exception {
        UUID id = TestDataFactory.DEFAULT_ID;
        UserResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.getById(id)).thenReturn(expectedResponse);

        String json = mockMvc.perform(get("/users/{userId}", id)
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
        UUID id = UUID.randomUUID();
        Mockito.when(userFacade.getById(id))
                .thenThrow(new ResourceNotFoundException("User with ID " + id + " not found."));

        mockMvc.perform(get("/users/{userId}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User with ID " + id + " not found."))
                .andExpect(jsonPath("$.path").value("/users/" + id));
    }

    @Test
    void register_validRequest_returnsCreatedUser() throws Exception {
        UserRegisterRequestDto request = TestDataFactory.createUserRegisterRequestDto();
        UserResponseDto response = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.register(any())).thenReturn(response);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        String resultJson = mockMvc.perform(post("/users/register")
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

        Mockito.when(userFacade.authenticate(any())).thenReturn(true);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        String responseJson = mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<UserLoginResponseDto> response = ObjectConverter.convertJsonToObject(responseJson,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });
        assertThat(response.getMessage()).isEqualTo("Login successful");
        assertThat(response.getData().getUserName()).isEqualTo(request.getEmail());
    }

    @Test
    void login_invalidCredentials_returnsUnauthorized() throws Exception {
        UserLoginRequestDto request = TestDataFactory.createUserLoginDto();

        Mockito.when(userFacade.authenticate(any())).thenReturn(false);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"))
                .andExpect(jsonPath("$.statusCode").value(401));
    }

    @Test
    void update_validRequest_returnsUpdatedUser() throws Exception {
        UUID userId = TestDataFactory.DEFAULT_ID;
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
}