package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.exceptions.UnauthorizedException;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = TestDataFactory.createUserEntity();
    }

    @Test
    void findById_userExists_returnsUser() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        User result = userService.findById(user.getId());

        assertThat(result).isEqualTo(user);
    }

    @Test
    void findById_userDoesNotExist_throwsException() {
        UUID unknownId = UUID.randomUUID();
        when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.findById(unknownId));
    }

    @Test
    void register_newUser_savesAndReturnsUserWithId() {
        User newUser = TestDataFactory.createUserEntity();
        newUser.setId(null);

        when(userRepository.existsByEmail(newUser.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(newUser.getPassword())).thenReturn("encodedPassword");

        User registered = userService.register(newUser);

        assertThat(registered.getId()).isNotNull();
        assertThat(registered.getPassword()).isEqualTo("encodedPassword");

        verify(userRepository).save(registered);
    }

    @Test
    void register_emailAlreadyExists_throwsConflictException() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.register(user));
    }

    @Test
    void authenticate_validCredentials_returnsTrue() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", user.getPassword())).thenReturn(true);

        boolean result = userService.authenticate(user.getEmail(), "secret123");

        assertThat(result).isTrue();
    }

    @Test
    void authenticate_invalidEmail_throwsUnauthorizedException() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> userService.authenticate("notfound@example.com", "somepass"));
    }

    @Test
    void authenticate_invalidPassword_throwsUnauthorizedException() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpass", user.getPassword())).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> userService.authenticate(user.getEmail(), "wrongpass"));
    }

    @Test
    void update_userExists_updatesUserAndReturns() {
        User updated = TestDataFactory.createUserEntity();
        updated.setFirstName("Updated");
        updated.setPassword("newpass");

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newpass")).thenReturn("encodedNewPass");

        User result = userService.update(user.getId(), updated);

        assertThat(result.getFirstName()).isEqualTo("Updated");
        assertThat(result.getPassword()).isEqualTo("encodedNewPass");

        verify(userRepository).save(updated);
    }

    @Test
    void update_userDoesNotExist_throwsResourceNotFoundException() {
        UUID unknownId = UUID.randomUUID();
        User updated = TestDataFactory.createUserEntity();
        updated.setId(unknownId);

        when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.update(unknownId, updated));
    }
}