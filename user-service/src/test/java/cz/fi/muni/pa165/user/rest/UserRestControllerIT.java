
package cz.fi.muni.pa165.user.rest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.model.User;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserRestControllerIT {
    @Autowired
    private UserRepository userRepository;
    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    @Autowired
    public UserRestControllerIT(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }
    @Test
    void register_validRequest_persistsUserAndReturnsCreated() throws Exception {
        UserRegisterRequestDto userRegisterRequestDto = TestDataFactory.createUserRegisterRequestDto();
        String requestJson = objectMapper.writeValueAsString(userRegisterRequestDto);
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("samueltuka1@gmail.com"));
    }
    @Test
    void register_duplicateEmail_returnsConflict() throws Exception {
        UserRegisterRequestDto dto = TestDataFactory.createUserRegisterRequestDto();
        String json = objectMapper.writeValueAsString(dto);
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User with email samueltuka1@gmail.com already exists"));
    }
    @Test
    void login_validCredentials_returnsSuccess() throws Exception {
        UserRegisterRequestDto registerDto = TestDataFactory.createUserRegisterRequestDto();
        String registerJson = objectMapper.writeValueAsString(registerDto);
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());
        UserLoginRequestDto loginDto = new UserLoginRequestDto(registerDto.getEmail(), registerDto.getPassword());
        String loginJson = objectMapper.writeValueAsString(loginDto);
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.userName").value(registerDto.getUserName()));
    }
    @Test
    void login_wrongPassword_returnsUnauthorized() throws Exception {
        UserRegisterRequestDto registerDto = TestDataFactory.createUserRegisterRequestDto();
        String registerJson = objectMapper.writeValueAsString(registerDto);
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());
        UserLoginRequestDto loginDto = new UserLoginRequestDto(registerDto.getEmail(), "wrongPassword");
        String loginJson = objectMapper.writeValueAsString(loginDto);
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }
    @Test
    void getUser_existingUser_returnsUser() throws Exception {
        UserRegisterRequestDto registerDto = TestDataFactory.createUserRegisterRequestDto();
        String registerJson = objectMapper.writeValueAsString(registerDto);
        String response = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(response,
                new TypeReference<>() {});
        Long userId = created.getData().getId();
        mockMvc.perform(get("/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(registerDto.getEmail()));
    }
    @Test
    void getUser_notExisting_returnsNotFound() throws Exception {
        mockMvc.perform(get("/users/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User with ID 9999 was not found."));
    }
    @Test
    void update_existingUser_returnsUpdatedUser() throws Exception {
        UserRegisterRequestDto registerDto = TestDataFactory.createUserRegisterRequestDto();
        String registerJson = objectMapper.writeValueAsString(registerDto);
        String response = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {});
        Long userId = created.getData().getId();
        UserUpdateRequestDto updateDto = TestDataFactory.createUpdateUserRequestDto();
        String updateJson = objectMapper.writeValueAsString(updateDto);
        mockMvc.perform(put("/users/{userId}", userId)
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: 9999"));
    }
    @Test
    void register_invalidRequest_returnsBadRequest() throws Exception {
        UserRegisterRequestDto invalidDto = new UserRegisterRequestDto();
        String json = objectMapper.writeValueAsString(invalidDto);
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }
    @Test
    void register_passwordIsHashedInDatabase() throws Exception {
        UserRegisterRequestDto dto = TestDataFactory.createUserRegisterRequestDto();
        String json = objectMapper.writeValueAsString(dto);
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
        User saved = userRepository.findActiveByEmail(dto.getEmail()).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo(dto.getPassword());
        assertThat(saved.getPassword()).startsWith("$2a$");
    }
    @Test
    void login_nullEmailAndPassword_returnsBadRequest() throws Exception {
        UserLoginRequestDto invalid = new UserLoginRequestDto(null, null);
        String json = objectMapper.writeValueAsString(invalid);
        mockMvc.perform(post("/users/login")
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
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }
    @Test
    void update_blankUsername_returnsBadRequest() throws Exception {
        UserRegisterRequestDto registerDto = TestDataFactory.createUserRegisterRequestDto();
        String registerJson = objectMapper.writeValueAsString(registerDto);
        String response = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<UserResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {});
        Long userId = created.getData().getId();
        UserUpdateRequestDto invalid = TestDataFactory.createUpdateUserRequestDto();
        invalid.setUserName(" ");
        String updateJson = objectMapper.writeValueAsString(invalid);
        mockMvc.perform(put("/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }
}