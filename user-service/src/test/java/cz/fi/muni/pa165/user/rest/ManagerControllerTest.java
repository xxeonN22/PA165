package cz.fi.muni.pa165.user.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.facade.ManagerFacade;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@ExtendWith(MockitoExtension.class)
class ManagerControllerTest {

    private final Long userId = TestDataFactory.DEFAULT_ID;

    private final String userEmail = TestDataFactory.DEFAULT_EMAIL;
    @Mock
    private ManagerFacade userFacade;
    @InjectMocks
    private ManagerController userController;

    @Test
    void register_validRequest_returnsCreatedUser() {
        ManagerCreateDto registerRequest = TestDataFactory.createUserRegisterRequestDto();
        ManagerResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.create(registerRequest)).thenReturn(expectedResponse);

        ResponseEntity<ApiResponseDto<ManagerResponseDto>> response = userController.register(registerRequest);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expectedResponse);

        Mockito.verify(userFacade, Mockito.times(1)).create(registerRequest);
    }


    @Test
    void getUser_existingId_returnsManager() {
        ManagerResponseDto expectedUser = TestDataFactory.createUserResponseDto();

        Mockito.when(userFacade.getByEmail(expectedUser.getEmail())).thenReturn(expectedUser);

        ResponseEntity<ApiResponseDto<ManagerResponseDto>> response = userController.getManagerByEmail(expectedUser.getEmail());

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expectedUser);

        Mockito.verify(userFacade, Mockito.times(1)).getByEmail(expectedUser.getEmail());
    }

    @Test
    void getUser_nonExistingManager_throwsResourceNotFoundException() {
        Mockito.when(userFacade.getByEmail(Mockito.any())).thenThrow(new ResourceNotFoundException("User not found"));

        assertThatThrownBy(() -> userController.getManagerByEmail(userEmail))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");

        Mockito.verify(userFacade, Mockito.times(1)).getByEmail(userEmail);
    }


    @Test
    void register_duplicateEmailOrUserName_throwsConflictException() {
        ManagerCreateDto registerRequest = TestDataFactory.createUserRegisterRequestDto();

        Mockito.when(userFacade.create(registerRequest))
                .thenThrow(new ConflictException("User with email or username already exists"));

        assertThatThrownBy(() -> userController.register(registerRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("User with email or username already exists");

        Mockito.verify(userFacade, Mockito.times(1)).create(registerRequest);
    }
}