package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.exceptions.UnauthorizedException;
import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.data.repository.ManagerRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerServiceTest {

    @Mock
    private ManagerRepository managerRepository;

    @InjectMocks
    private ManagerServiceImpl managerService;

    private Manager manager;

    @BeforeEach
    void setUp() {
        manager = TestDataFactory.createManagerEntity();
    }

    @Test
    void findById_userExists_returnsManager() {
        when(managerRepository.findActiveById(manager.getId())).thenReturn(Optional.of(manager));

        Manager result = managerService.findById(manager.getId());

        assertThat(result).isEqualTo(manager);
    }

    @Test
    void findById_userDoesNotExist_throwsException() {
        Long unknownId = 1000L;
        when(managerRepository.findActiveById(unknownId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> managerService.findById(unknownId));
    }

    @Test
    void register_newManager_savesAndReturnsManagerWithId() {
        Manager newManager = TestDataFactory.createManagerEntity();
        newManager.setId(null);

        Manager savedManager = TestDataFactory.createManagerEntity();
        savedManager.setId(1L);


        when(managerRepository.existsActiveByEmail(newManager.getEmail())).thenReturn(false);
        when(managerRepository.save(any(Manager.class))).thenReturn(savedManager);

        Manager registered = managerService.create(newManager);

        assertThat(registered.getId()).isNotNull();

        verify(managerRepository).save(any(Manager.class));
    }

    @Test
    void register_emailAlreadyExists_throwsConflictException() {
        when(managerRepository.existsActiveByEmail(manager.getEmail())).thenReturn(true);

        assertThrows(ConflictException.class, () -> managerService.create(manager));
    }
}