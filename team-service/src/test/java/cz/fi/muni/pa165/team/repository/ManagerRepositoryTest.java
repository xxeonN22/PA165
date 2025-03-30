package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.model.Manager;
import cz.fi.muni.pa165.team.data.repository.ManagerRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ManagerRepositoryTest {

    private final UUID managerId = TestDataFactory.MANAGER_ID;
    private final UUID teamId = TestDataFactory.TEAM_ID_1;
    private ManagerRepository repository;

    @BeforeEach
    void setUp() {
        repository = new ManagerRepository();

        Manager manager = TestDataFactory.createManagerEntity();
        manager.setTeam(TestDataFactory.createTeamEntityOne());

        repository.save(manager);
    }

    @Test
    void findById_existingManager_returnsManager() {
        Optional<Manager> found = repository.findById(managerId);

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void findById_notExisting_returnsEmpty() {
        Optional<Manager> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOneManager() {
        List<Manager> all = repository.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void save_newManager_canBeRetrieved() {
        UUID newId = UUID.randomUUID();
        Manager newManager = TestDataFactory.createManagerEntity();
        newManager.setId(newId);
        newManager.setEmail("new.manager@example.com");

        repository.save(newManager);

        Optional<Manager> found = repository.findById(newId);

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("new.manager@example.com");
    }

    @Test
    void delete_existingManager_removedSuccessfully() {
        repository.delete(managerId);

        Optional<Manager> found = repository.findById(managerId);
        assertThat(found).isEmpty();
    }

    @Test
    void findByTeamId_existingTeam_returnsManager() {
        Optional<Manager> found = repository.findByTeamId(teamId);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(managerId);
    }

    @Test
    void findByTeamId_notExisting_returnsEmpty() {
        Optional<Manager> found = repository.findByTeamId(TestDataFactory.TEAM_ID_2);

        assertThat(found).isEmpty();
    }

    @Test
    void existsById_existingId_returnsTrue() {
        boolean exists = repository.existsById(managerId);

        assertThat(exists).isTrue();
    }

    @Test
    void existsById_notExisting_returnsFalse() {
        boolean exists = repository.existsById(UUID.randomUUID());

        assertThat(exists).isFalse();
    }

    @Test
    void findByTeamId_nullTeam_returnsEmpty() {
        Manager manager = TestDataFactory.createManagerEntity();
        manager.setId(UUID.randomUUID());

        repository.save(manager);

        UUID unusedTeamId = TestDataFactory.TEAM_ID_2;

        Optional<Manager> found = repository.findByTeamId(unusedTeamId);

        assertThat(found).isNotPresent();
    }
}
