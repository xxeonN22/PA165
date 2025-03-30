package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.model.Team;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TeamRepositoryTest {

    private final UUID teamId = TestDataFactory.TEAM_ID_1;
    private final String teamName = "Team One";
    private TeamRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TeamRepository();

        Team team = TestDataFactory.createTeamEntityOne();
        repository.save(team);
    }

    @Test
    void findById_existingTeam_returnsTeam() {
        Optional<Team> found = repository.findById(teamId);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(teamName);
    }

    @Test
    void findById_notExisting_returnsEmpty() {
        Optional<Team> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findByName_existingName_returnsTeam() {
        Optional<Team> found = repository.findByName(teamName);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(teamId);
    }

    @Test
    void findByName_notExisting_returnsEmpty() {
        Optional<Team> found = repository.findByName("Nonexistent Team");

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOneTeam() {
        List<Team> all = repository.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getId()).isEqualTo(teamId);
    }

    @Test
    void save_newTeam_canBeRetrieved() {
        UUID newId = UUID.randomUUID();
        Team newTeam = TestDataFactory.createTeamEntityTwo();
        newTeam.setId(newId);
        newTeam.setName("New Team");

        repository.save(newTeam);

        Optional<Team> found = repository.findById(newId);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("New Team");
    }

    @Test
    void delete_existingTeam_removedSuccessfully() {
        repository.delete(teamId);

        Optional<Team> found = repository.findById(teamId);

        assertThat(found).isEmpty();
    }

    @Test
    void saveAll_multipleTeams_canBeRetrieved() {
        UUID newId1 = UUID.randomUUID();
        UUID newId2 = UUID.randomUUID();

        Team team1 = TestDataFactory.createTeamEntityOne();
        team1.setId(newId1);
        team1.setName("Bulk Team One");

        Team team2 = TestDataFactory.createTeamEntityTwo();
        team2.setId(newId2);
        team2.setName("Bulk Team Two");

        repository.saveAll(List.of(team1, team2));

        List<Team> all = repository.findAll();

        assertThat(all).hasSize(3);
        assertThat(all.stream().anyMatch(t -> t.getId().equals(newId1))).isTrue();
        assertThat(all.stream().anyMatch(t -> t.getId().equals(newId2))).isTrue();
    }
}
