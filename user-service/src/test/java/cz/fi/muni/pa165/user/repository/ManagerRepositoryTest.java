package cz.fi.muni.pa165.user.repository;

import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.data.repository.ManagerRepository;
import cz.fi.muni.pa165.user.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ManagerRepositoryTest {

    private static final String NON_EXISTENT_EMAIL = "nonexistent@gmail.com";

    @Autowired
    private ManagerRepository managerRepository;
    private Manager defaultUser;

    @BeforeEach
    void setUp() {
        defaultUser = TestDataFactory.createManagerEntity();

        managerRepository.saveAll(List.of(defaultUser));
    }

    @Test
    void findById_userExists_returnsUser() {
        Optional<Manager> result = managerRepository.findById(defaultUser.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(defaultUser);
    }

    @Test
    void findById_userDoesNotExist_returnsEmptyOptional() {
        Long nonExistentId = 650L;

        Optional<Manager> result = managerRepository.findById(nonExistentId);

        assertThat(result).isEmpty();
    }

    @Test
    void existsByEmail_emailExists_returnsTrue() {
        boolean exists = managerRepository.existsActiveByEmail(defaultUser.getEmail());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByEmail_emailDoesNotExist_returnsFalse() {
        boolean exists = managerRepository.existsActiveByEmail(NON_EXISTENT_EMAIL);

        assertThat(exists).isFalse();
    }

    @Test
    void save_newManager_canBeRetrieved() {
        Manager newManager = TestDataFactory.createAnotherManagerEntity();

        managerRepository.save(newManager);

        Optional<Manager> result = managerRepository.findById(newManager.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(newManager);
    }
}