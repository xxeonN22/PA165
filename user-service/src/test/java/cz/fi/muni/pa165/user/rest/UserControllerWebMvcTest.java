package cz.fi.muni.pa165.user.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.user.api.dto.UserDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginDto;
import cz.fi.muni.pa165.user.api.dto.UserResponseDto;
import cz.fi.muni.pa165.user.exceptions.ConflictException;
import cz.fi.muni.pa165.user.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.facade.UserFacade;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserFacade userFacade;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_validRequest_returns201() throws Exception {
        UserDto dto = TestDataFactory.createUserDto();
        UserResponseDto responseDto = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.register(any(UserDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(dto.getEmail()));
    }

    @Test
    void register_conflictEmail_returns409() throws Exception {
        UserDto dto = TestDataFactory.createUserDto();

        Mockito.when(userFacade.register(any(UserDto.class)))
                .thenThrow(new ConflictException("User with email already exists"));

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("User with email already exists"));
    }

    @Test
    void login_validCredentials_returns200() throws Exception {
        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail("john.doe@example.com");
        loginDto.setPassword("secret123");

        Mockito.when(userFacade.authenticate(any(UserLoginDto.class))).thenReturn(true);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk());
    }

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail("john.doe@example.com");
        loginDto.setPassword("wrongpassword");

        Mockito.when(userFacade.authenticate(any(UserLoginDto.class))).thenReturn(false);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getUser_userFound_returns200() throws Exception {
        UUID userId = TestDataFactory.DEFAULT_ID;
        Mockito.when(userFacade.getById(eq(userId))).thenReturn(TestDataFactory.createUserResponseDto());

        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()));
    }

    @Test
    void getUser_userNotFound_returns404() throws Exception {
        UUID userId = TestDataFactory.DEFAULT_ID;

        Mockito.when(userFacade.getById(eq(userId)))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void updateUser_validRequest_returns200() throws Exception {
        UUID userId = TestDataFactory.DEFAULT_ID;
        UserDto dto = TestDataFactory.createUserDto();
        UserResponseDto responseDto = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.update(eq(userId), any(UserDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()));
    }

    @Test
    void updateUser_userNotFound_returns404() throws Exception {
        UUID userId = TestDataFactory.DEFAULT_ID;
        UserDto dto = TestDataFactory.createUserDto();

        Mockito.when(userFacade.update(eq(userId), any(UserDto.class)))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(put("/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void updateUser_invalidBody_returns400() throws Exception {
        UUID userId = TestDataFactory.DEFAULT_ID;
        UserDto dto = TestDataFactory.createUserDto();
        dto.setEmail("invalid");

        mockMvc.perform(put("/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0]").value("email: Not valid email format"));
    }
}