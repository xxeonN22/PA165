package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TeamRepositoryTest {

    private TeamRepository teamRepository;

    @BeforeEach
    void setUp() {
        teamRepository = new TeamRepository();
    }

    @Test
    void saveAndFindById_shouldReturnSavedTeam() {
        Team team = TestDataFactory.createTeam();
        teamRepository.save(team);

        Optional<Team> found = teamRepository.findById(team.getId());

        assertThat(found).isPresent().contains(team);
    }

    @Test
    void findById_shouldReturnEmptyIfNotExists() {
        Optional<Team> result = teamRepository.findById(UUID.randomUUID());
        assertThat(result).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllTeams() {
        Team team1 = TestDataFactory.createTeam();
        Team team2 = TestDataFactory.createTeam().toBuilder()
                .id(UUID.randomUUID())
                .name("HC Slovan Bratislava")
                .build();

        teamRepository.save(team1);
        teamRepository.save(team2);

        List<Team> result = teamRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(team1, team2);
    }

    @Test
    void delete_shouldRemoveTeam() {
        Team team = TestDataFactory.createTeam();
        teamRepository.save(team);

        teamRepository.delete(team.getId());

        assertThat(teamRepository.findById(team.getId())).isEmpty();
    }
}