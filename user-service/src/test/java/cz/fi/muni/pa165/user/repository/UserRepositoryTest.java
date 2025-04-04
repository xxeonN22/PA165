package cz.fi.muni.pa165.user.repository;

import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryTest {

    private UserRepository userRepository;

    private User defaultUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();

        defaultUser = TestDataFactory.createUserEntity();
        adminUser = TestDataFactory.createAdminUserEntity();

        userRepository.saveAll(List.of(defaultUser, adminUser));
    }

    @Test
    void findById_userExists_returnsUser() {
        Optional<User> result = userRepository.findById(defaultUser.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(defaultUser);
    }

    @Test
    void findById_userDoesNotExist_returnsEmptyOptional() {
        UUID unknownId = UUID.randomUUID();

        Optional<User> result = userRepository.findById(unknownId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByEmail_userExists_returnsUser() {
        Optional<User> result = userRepository.findByEmail(adminUser.getEmail());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(adminUser);
    }

    @Test
    void findByEmail_userDoesNotExist_returnsEmptyOptional() {
        Optional<User> result = userRepository.findByEmail("missing@example.com");

        assertThat(result).isEmpty();
    }

    @Test
    void existsByEmail_emailExists_returnsTrue() {
        boolean exists = userRepository.existsByEmail(defaultUser.getEmail());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByEmail_emailDoesNotExist_returnsFalse() {
        boolean exists = userRepository.existsByEmail("unknown@email.com");

        assertThat(exists).isFalse();
    }

    @Test
    void save_newUser_canBeRetrieved() {
        User newUser = User.builder()
                .id(UUID.randomUUID())
                .firstName("New")
                .lastName("User")
                .userName("newuser")
                .email("new.user@example.com")
                .password("newpass")
                .role(defaultUser.getRole())
                .build();

        userRepository.save(newUser);

        Optional<User> result = userRepository.findById(newUser.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(newUser);
    }
}