package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.exceptions.ConflictException;
import cz.fi.muni.pa165.user.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.exceptions.UnauthorizedException;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setup() {
        testUser = TestDataFactory.createUserEntity();
    }

    @Test
    void findById_existingUser_returnsUser() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        User found = userService.findById(testUser.getId());

        assertThat(found).isEqualTo(testUser);
    }

    @Test
    void findById_nonExistingUser_throwsException() {
        when(userRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("was not found");
    }

    @Test
    void register_uniqueEmail_savesUser() {
        when(userRepository.existsByEmail(testUser.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(testUser.getPassword())).thenReturn("encodedPassword");

        User result = userService.register(testUser);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getPassword()).isEqualTo("encodedPassword");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_existingEmail_throwsConflict() {
        when(userRepository.existsByEmail(testUser.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> userService.register(testUser))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    void authenticate_validCredentials_returnsTrue() {
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("secret123", testUser.getPassword())).thenReturn(true);

        boolean authenticated = userService.authenticate(testUser.getEmail(), "secret123");

        assertThat(authenticated).isTrue();
    }

    @Test
    void authenticate_invalidEmail_throwsUnauthorized() {
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.authenticate(testUser.getEmail(), "whatever"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void authenticate_invalidPassword_throwsUnauthorized() {
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrong", testUser.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> userService.authenticate(testUser.getEmail(), "wrong"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void update_existingUser_updatesUser() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");

        User updated = userService.update(testUser.getId(), testUser);

        assertThat(updated.getPassword()).isEqualTo("encodedPassword");

        verify(userRepository).save(updated);
    }

    @Test
    void update_nonExistingUser_throwsResourceNotFound() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(testUser.getId(), testUser))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");

        verify(userRepository, never()).save(any());
    }
}
