package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.rest.exceptionhandling.CustomRestGlobalExceptionHandler;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.facade.ManagerFacade;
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

@WebMvcTest(controllers = {ManagerController.class})
@Import({CustomRestGlobalExceptionHandler.class})
@AutoConfigureMockMvc(addFilters = false)
class ManagerControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ManagerFacade userFacade;

    private final Long userId = TestDataFactory.DEFAULT_ID;

    private final String userEmail = TestDataFactory.DEFAULT_EMAIL;

    @Test
    void getUser_userExists_returnsManagerResponseDto() throws Exception {
        ManagerResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.getByEmail(userEmail)).thenReturn(expectedResponse);

        String json = mockMvc.perform(get("/managers/by-email/{userEmail}", userEmail)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<ManagerResponseDto> actual = ObjectConverter.convertJsonToObject(json,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });

        assertThat(actual.getData()).isEqualTo(expectedResponse);
    }

    @Test
    void getUser_managerNotFound_returnsNotFound() throws Exception {
        Mockito.when(userFacade.getByEmail(userEmail))
                .thenThrow(new ResourceNotFoundException("User with email " + userEmail + " not found."));

        mockMvc.perform(get("/managers/by-email/{userEmail}", userEmail)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("User with email " + userEmail + " not found."))
                .andExpect(jsonPath("$.path").value("/managers/by-email/samueltuka1@gmail.com"));
    }

    @Test
    @WithMockUser(authorities = {"SCOPE_test_1"})
    void register_validRequest_returnsCreatedUser() throws Exception {
        ManagerCreateDto request = TestDataFactory.createUserRegisterRequestDto();
        ManagerResponseDto response = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.create(any())).thenReturn(response);

        String requestJson = ObjectConverter.convertObjectToJson(request);

        String resultJson = mockMvc.perform(post("/managers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ApiResponseDto<ManagerResponseDto> actual = ObjectConverter.convertJsonToObject(resultJson,
                new com.fasterxml.jackson.core.type.TypeReference<>() {
                });
        assertThat(actual.getData()).isEqualTo(response);
    }


    @Test
    void registerUser_emailOrUserNameAlreadyExists_returnsConflict() throws Exception {
        ManagerCreateDto registerRequest = TestDataFactory.createUserRegisterRequestDto();

        Mockito.when(userFacade.create(Mockito.any(ManagerCreateDto.class)))
                .thenThrow(new ConflictException("User with email or username already exists"));

        String requestJson = ObjectConverter.convertObjectToJson(registerRequest);

        mockMvc.perform(post("/managers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CONFLICT.value()))
                .andExpect(jsonPath("$.message").value("User with email or username already exists"));

        Mockito.verify(userFacade, Mockito.times(1)).create(Mockito.any(ManagerCreateDto.class));
    }
}