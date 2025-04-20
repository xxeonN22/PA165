package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.exceptions.UnauthorizedException;
import cz.fi.muni.pa165.data.model.User;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
        when(userRepository.findActiveById(user.getId())).thenReturn(Optional.of(user));

        User result = userService.findById(user.getId());

        assertThat(result).isEqualTo(user);
    }

    @Test
    void findById_userDoesNotExist_throwsException() {
        Long unknownId = 1000L;
        when(userRepository.findActiveById(unknownId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.findById(unknownId));
    }

    @Test
    void register_newUser_savesAndReturnsUserWithId() {
        User newUser = TestDataFactory.createUserEntity();
        newUser.setId(null);

        User savedUser = TestDataFactory.createUserEntity();
        savedUser.setId(1L);
        savedUser.setPassword("encodedPassword");


        when(userRepository.existsActiveByEmail(newUser.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(newUser.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User registered = userService.register(newUser);

        assertThat(registered.getId()).isNotNull();
        assertThat(registered.getPassword()).isEqualTo("encodedPassword");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_emailAlreadyExists_throwsConflictException() {
        when(userRepository.existsActiveByEmail(user.getEmail())).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.register(user));
    }

    @Test
    void register_usernameAlreadyExists_throwsConflictException() {
        User user = TestDataFactory.createUserEntity();

        when(userRepository.existsActiveByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.existsActiveByUserName(user.getUserName())).thenReturn(true);

        assertThrows(ConflictException.class, () -> userService.register(user));

        verify(userRepository, never()).save(any(User.class));
        verify(userRepository).existsActiveByEmail(user.getEmail());
        verify(userRepository).existsActiveByUserName(user.getUserName());
    }

    @Test
    void authenticate_validCredentials_returnsTrue() {
        User user = TestDataFactory.createUserEntity();
        when(userRepository.findActiveByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", user.getPassword())).thenReturn(true);

        User result = userService.authenticate(user.getEmail(), "secret123");
        assertThat(result).isEqualTo(user);
    }

    @Test
    void authenticate_invalidEmail_throwsUnauthorizedException() {
        when(userRepository.findActiveByEmail("notfound@example.com")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> userService.authenticate("notfound@example.com", "somepass"));
    }

    @Test
    void authenticate_invalidPassword_throwsUnauthorizedException() {
        when(userRepository.findActiveByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpass", user.getPassword())).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> userService.authenticate(user.getEmail(), "wrongpass"));
    }

    @Test
    void update_userExists_updatesUserAndReturns() {
        User existingUser = TestDataFactory.createUserEntity();
        User updated = TestDataFactory.createUserEntity();
        updated.setFirstName("Updated");
        updated.setPassword("newpass");

        User savedUser = TestDataFactory.createUserEntity();
        savedUser.setFirstName("Updated");
        savedUser.setPassword("encodedNewPass");

        when(userRepository.findActiveById(existingUser.getId())).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newpass")).thenReturn("encodedNewPass");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.update(existingUser.getId(), updated);

        assertThat(result.getFirstName()).isEqualTo("Updated");
        assertThat(result.getPassword()).isEqualTo("encodedNewPass");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void update_userDoesNotExist_throwsResourceNotFoundException() {
        Long unknownId = 1000L;
        User updated = TestDataFactory.createUserEntity();
        updated.setId(unknownId);

        when(userRepository.findActiveById(unknownId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.update(unknownId, updated));
    }

    @Test
    void update_passwordIsBlank_keepsOriginalPassword() {
        User existingUser = TestDataFactory.createUserEntity();
        existingUser.setPassword("originalEncodedPass");

        User updated = TestDataFactory.createUserEntity();
        updated.setPassword("    ");

        when(userRepository.findActiveById(existingUser.getId())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.update(existingUser.getId(), updated);

        assertThat(result.getPassword()).isEqualTo("originalEncodedPass");
    }

    @Test
    void update_passwordIsEmptyString_keepsOriginalPassword() {
        User existingUser = TestDataFactory.createUserEntity();
        existingUser.setPassword("originalEncodedPass");

        User updated = TestDataFactory.createUserEntity();
        updated.setPassword("");

        when(userRepository.findActiveById(existingUser.getId())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.update(existingUser.getId(), updated);

        assertThat(result.getPassword()).isEqualTo("originalEncodedPass");
    }

    @Test
    void delete_existingUser_softDeletesUser() {
        when(userRepository.findActiveById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.delete(user.getId());

        assertThat(user.getDeletedAt()).isNotNull();
        verify(userRepository).save(user);
    }

    @Test
    void delete_nonExistingUser_throwsResourceNotFoundException() {
        Long nonExistentId = 9999L;

        when(userRepository.findActiveById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.delete(nonExistentId));

        verify(userRepository, never()).save(any(User.class));
    }
}