package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.mappers.ManagerMapper;
import cz.fi.muni.pa165.user.service.ManagerService;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerFacadeImplTest {

    @Mock
    private ManagerService managerService;

    @Mock
    private ManagerMapper mapper;

    @InjectMocks
    private ManagerFacadeImpl userFacade;

    private Manager manager;

    @BeforeEach
    void setup() {
        this.manager = TestDataFactory.createManagerEntity();
    }

    @Test
    void register_validRequest_returnsUserResponseDto() {
        ManagerCreateDto requestDto = TestDataFactory.createUserRegisterRequestDto();
        ManagerResponseDto expectedResponse = TestDataFactory.createUserResponseDto();

        when(managerService.create(any(Manager.class))).thenReturn(manager);
        when(mapper.toDto(manager)).thenReturn(expectedResponse);

        ManagerResponseDto result = userFacade.create(requestDto);

        assertThat(result).isEqualTo(expectedResponse);
        verify(managerService).create(any(Manager.class));
        verify(mapper).toDto(manager);
    }

    @Test
    void getById_userExists_returnsUserResponseDto() {
        ManagerResponseDto dto = TestDataFactory.createUserResponseDto();

        when(managerService.findById(manager.getId())).thenReturn(manager);
        when(mapper.toDto(manager)).thenReturn(dto);

        ManagerResponseDto result = userFacade.getById(manager.getId());

        assertThat(result).isEqualTo(dto);
        verify(managerService).findById(manager.getId());
        verify(mapper).toDto(manager);
    }

}