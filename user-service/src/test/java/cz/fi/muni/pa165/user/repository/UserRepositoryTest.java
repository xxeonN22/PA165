package cz.fi.muni.pa165.user.repository;

import cz.fi.muni.pa165.user.data.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    private static final String NON_EXISTENT_EMAIL = "nonexistent@gmail.com";

    @Autowired
    private UserRepository userRepository;
    private User defaultUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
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
        Long nonExistentId = 650L;

        Optional<User> result = userRepository.findById(nonExistentId);

        assertThat(result).isEmpty();
    }

    @Test
    void findByEmail_userExists_returnsUser() {
        Optional<User> result = userRepository.findActiveByEmail(adminUser.getEmail());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(adminUser);
    }

    @Test
    void findByEmail_userDoesNotExist_returnsEmptyOptional() {
        Optional<User> result = userRepository.findActiveByEmail(NON_EXISTENT_EMAIL);

        assertThat(result).isEmpty();
    }

    @Test
    void existsByEmail_emailExists_returnsTrue() {
        boolean exists = userRepository.existsActiveByEmail(defaultUser.getEmail());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByEmail_emailDoesNotExist_returnsFalse() {
        boolean exists = userRepository.existsActiveByEmail(NON_EXISTENT_EMAIL);

        assertThat(exists).isFalse();
    }

    @Test
    void save_newUser_canBeRetrieved() {
        User newUser = TestDataFactory.createAnotherUserEntity();

        userRepository.save(newUser);

        Optional<User> result = userRepository.findById(newUser.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(newUser);
    }

    @Test
    void findActiveById_userSoftDeleted_returnsEmptyOptional() {
        defaultUser.setDeletedAt(Instant.now());
        userRepository.save(defaultUser);

        Optional<User> result = userRepository.findActiveById(defaultUser.getId());

        assertThat(result).isEmpty();
    }

    @Test
    void existsByUserName_userNameExists_returnsTrue() {
        boolean exists = userRepository.existsActiveByUserName(defaultUser.getUserName());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByUserName_userNameDoesNotExist_returnsFalse() {
        boolean exists = userRepository.existsActiveByUserName("nonexistentUserName");

        assertThat(exists).isFalse();
    }

    @Test
    void existsByUserName_userSoftDeleted_returnsFalse() {
        defaultUser.setDeletedAt(Instant.now());
        userRepository.save(defaultUser);

        boolean exists = userRepository.existsActiveByUserName(defaultUser.getUserName());

        assertThat(exists).isFalse();
    }
}