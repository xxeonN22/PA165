package cz.fi.muni.pa165.user.repository;

import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.enums.UserRole;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryTest {

    private UserRepository userRepository;

    private final UUID userId = TestDataFactory.DEFAULT_ID;
    private final String email = TestDataFactory.EMAIL;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();

        User user = new User();
        user.setId(userId);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUserName("john doe");
        user.setEmail(email);
        user.setPassword("hashed123");
        user.setRole(UserRole.MANAGER);

        userRepository.save(user);
    }

    @Test
    void findById_existingUser_returnsUser() {
        Optional<User> found = userRepository.findById(userId);

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo(email);
    }

    @Test
    void findByEmail_existingUser_returnsUser() {
        Optional<User> found = userRepository.findByEmail(email);

        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("John");
    }

    @Test
    void findByEmail_notExisting_returnsEmpty() {
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");

        assertThat(found).isEmpty();
    }

    @Test
    void existsByEmail_existingEmail_returnsTrue() {
        boolean exists = userRepository.existsByEmail(email);

        assertThat(exists).isTrue();
    }

    @Test
    void existsByEmail_nonExistingEmail_returnsFalse() {
        boolean exists = userRepository.existsByEmail("nope@example.com");

        assertThat(exists).isFalse();
    }

    @Test
    void save_newUser_canBeRetrieved() {
        UUID newId = UUID.randomUUID();
        User newUser = new User();

        newUser.setId(newId);
        newUser.setFirstName("Jane");
        newUser.setLastName("Smith");
        newUser.setUserName("janesmith");
        newUser.setEmail("jane@example.com");
        newUser.setPassword("password123");
        newUser.setRole(UserRole.MANAGER);

        userRepository.save(newUser);

        Optional<User> found = userRepository.findById(newId);
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("jane@example.com");
    }
}
