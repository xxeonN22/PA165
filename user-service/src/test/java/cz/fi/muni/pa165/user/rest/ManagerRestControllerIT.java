package cz.fi.muni.pa165.user.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.data.repository.ManagerRepository;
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
class ManagerRestControllerIT {
    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final ManagerRepository userRepository;
    private ManagerCreateDto managerCreateDto;

    @Autowired
    public ManagerRestControllerIT(MockMvc mockMvc, ObjectMapper objectMapper, ManagerRepository userRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
    }

    @BeforeEach
    void setUp() {
        this.managerCreateDto = TestDataFactory.createUserRegisterRequestDto();
    }

    @Test
    void register_validRequest_persistsUserAndReturnsCreated() throws Exception {
        String requestJson = objectMapper.writeValueAsString(managerCreateDto);
        mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("samueltuka1@gmail.com"));
    }

    @Test
    void register_duplicateEmail_returnsConflict() throws Exception {
        String json = objectMapper.writeValueAsString(managerCreateDto);
        mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User with email samueltuka1@gmail.com already exists"));
    }


    @Test
    void getUser_existingUser_returnsUser() throws Exception {
        String registerJson = objectMapper.writeValueAsString(managerCreateDto);
        String response = mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        ApiResponseDto<ManagerResponseDto> created = objectMapper.readValue(response,
                new TypeReference<>() {
                });
        String email = created.getData().getEmail();
        mockMvc.perform(get("/managers/by-email/{userEmail}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(managerCreateDto.getEmail()));
    }

    @Test
    void getUser_notExisting_returnsNotFound() throws Exception {
        mockMvc.perform(get("/managers/by-email/aa@bb.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Manager with email aa@bb.com was not found."));
    }

    @Test
    void register_invalidRequest_returnsBadRequest() throws Exception {
        ManagerCreateDto invalidDto = new ManagerCreateDto();
        String json = objectMapper.writeValueAsString(invalidDto);
        mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void register_existingEmailOrUserName_returnsConflict() throws Exception {
        String registerJson = objectMapper.writeValueAsString(managerCreateDto);

        mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_1_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/managers")
                        .header(HttpHeaders.AUTHORIZATION, cz.fi.muni.pa165.user.TestDataFactory.JWT_TEST_2_SCOPE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CONFLICT.value()))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("User with email " + managerCreateDto.getEmail() + " already exists"));
    }
}