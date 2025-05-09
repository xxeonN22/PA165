package cz.fi.muni.pa165.user.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.data.User;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.security.TestSecurityConfig;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestSecurityConfig.class)
class UserRestControllerIT {
    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private UserRegisterRequestDto userRegisterRequestDto;

    @Autowired
    public UserRestControllerIT(MockMvc mockMvc, ObjectMapper objectMapper, UserRepository userRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
    }

    @BeforeEach
    void setUp() {
        this.userRegisterRequestDto = TestDataFactory.createUserRegisterRequestDto();
    }

    @Test
    void register_validRequest_persistsUserAndReturnsCreated() throws Exception {
        String requestJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("samueltuka1@gmail.com"));
    }

    @Test
    void register_duplicateEmail_returnsConflict() throws Exception {
        String json = objectMapper.writeValueAsString(userRegisterRequestDto);
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User with email samueltuka1@gmail.com already exists"));
    }

    @Test
    void login_validCredentials_returnsSuccess() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());
        UserLoginRequestDto loginDto = new UserLoginRequestDto(userRegisterRequestDto.getEmail(), userRegisterRequestDto.getPassword());
        String loginJson = objectMapper.writeValueAsString(loginDto);
        mockMvc.perform(post("/auth")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.userName").value(userRegisterRequestDto.getUserName()));
    }

    @Test
    void login_wrongPassword_returnsUnauthorized() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());
        UserLoginRequestDto loginDto = new UserLoginRequestDto(userRegisterRequestDto.getEmail(), "wrongPassword");
        String loginJson = objectMapper.writeValueAsString(loginDto);
        mockMvc.perform(post("/auth")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void getUser_existingUser_returnsUser() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        String response = mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(response,
                new TypeReference<>() {
                });
        Long userId = created.getData().getId();
        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(userRegisterRequestDto.getEmail()));
    }

    @Test
    void getUser_notExisting_returnsNotFound() throws Exception {
        mockMvc.perform(get("/users/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with ID 9999 was not found."));
    }

    @Test
    void update_existingUser_returnsUpdatedUser() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        String response = mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long userId = created.getData().getId();
        UserUpdateRequestDto updateDto = TestDataFactory.createUpdateUserRequestDto();
        String updateJson = objectMapper.writeValueAsString(updateDto);
        mockMvc.perform(put("/users/{userId}", userId)
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Samuel"))
                .andExpect(jsonPath("$.data.userName").value("sam22"));
    }

    @Test
    void update_nonExistingUser_returnsNotFound() throws Exception {
        UserUpdateRequestDto updateDto = TestDataFactory.createUpdateUserRequestDto();
        String json = objectMapper.writeValueAsString(updateDto);
        mockMvc.perform(put("/users/{userId}", 9999L)
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with ID 9999 was not found."));
    }

    @Test
    void register_invalidRequest_returnsBadRequest() throws Exception {
        UserRegisterRequestDto invalidDto = new UserRegisterRequestDto();
        String json = objectMapper.writeValueAsString(invalidDto);
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void register_passwordIsHashedInDatabase() throws Exception {
        String json = objectMapper.writeValueAsString(userRegisterRequestDto);
        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
        User saved = userRepository.findActiveByEmail(userRegisterRequestDto.getEmail()).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo(userRegisterRequestDto.getPassword());
        assertThat(saved.getPassword()).startsWith("$2a$");
    }

    @Test
    void login_nullEmailAndPassword_returnsBadRequest() throws Exception {
        UserLoginRequestDto invalid = new UserLoginRequestDto(null, null);
        String json = objectMapper.writeValueAsString(invalid);
        mockMvc.perform(post("/auth")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void login_blankEmailAndPassword_returnsBadRequest() throws Exception {
        UserLoginRequestDto invalid = new UserLoginRequestDto(" ", "");
        String json = objectMapper.writeValueAsString(invalid);
        mockMvc.perform(post("/auth")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void update_blankUsername_returnsBadRequest() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        String response = mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long userId = created.getData().getId();
        UserUpdateRequestDto invalid = TestDataFactory.createUpdateUserRequestDto();
        invalid.setUserName(" ");
        String updateJson = objectMapper.writeValueAsString(invalid);
        mockMvc.perform(put("/users/{userId}", userId)
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void delete_existingUser_returnsNoContent() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);

        String responseJson = mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(responseJson, new TypeReference<>() {
        });
        Long userId = created.getData().getId();

        mockMvc.perform(delete("/users/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with ID " + userId + " was not found."));
    }

    @Test
    void register_existingEmailOrUserName_returnsConflict() throws Exception {
        String registerJson = objectMapper.writeValueAsString(userRegisterRequestDto);

        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/users")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_2_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CONFLICT.value()))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("User with email " + userRegisterRequestDto.getEmail() + " already exists"));
    }
}