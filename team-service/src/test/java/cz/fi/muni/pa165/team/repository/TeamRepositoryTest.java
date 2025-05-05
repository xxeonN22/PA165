package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TeamRepositoryTest {

    private final Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;

    @Autowired
    private TeamRepository teamRepository;
    @Autowired

    private EuropeChampionsLeagueRepository leagueRepository;
    private EuropeChampionsLeague league;

    @BeforeEach
    void setUp() {
        this.league = leagueRepository.save(
                TestDataFactory.createLeagueWithName("League_1")
        );
    }

    @Test
    void saveAndFindById_shouldReturnSavedTeam() {
        Team team = TestDataFactory.createTeamInLeague(league, 100L, budgetId, "HC Košice");
        teamRepository.save(team);

        Optional<Team> found = teamRepository.findById(team.getId());

        assertThat(found).isPresent().contains(team);
    }

    @Test
    void findById_shouldReturnEmptyIfNotExists() {
        Optional<Team> result = teamRepository.findById(9999L);
        assertThat(result).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllTeams() {
        Team team1 = TestDataFactory.createTeamInLeague(league, 101L, 99L, "HC Košice");
        Team team2 = TestDataFactory.createTeamInLeague(league, 102L, 100L, "HC Slovan Bratislava");

        teamRepository.saveAll(List.of(team1, team2));

        List<Team> result = teamRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(team1, team2);
    }

    @Test
    void delete_shouldRemoveTeam() {
        Team team = TestDataFactory.createTeamInLeague(league, 103L, budgetId, "HC Poprad");
        teamRepository.save(team);

        teamRepository.deleteById(team.getId());

        assertThat(teamRepository.findById(team.getId())).isEmpty();
    }

    @Test
    void findAllActive_shouldReturnOnlyActiveTeams() {
        Team activeTeam = TestDataFactory.createAvailableTeam().toBuilder()
                .league(league)
                .budgetId(budgetId)
                .build();

        Team deletedTeam = TestDataFactory.createDeletedTeam().toBuilder()
                .league(league)
                .budgetId(999L)
                .build();

        teamRepository.saveAll(List.of(activeTeam, deletedTeam));

        List<Team> result = teamRepository.findAllActive();

        assertThat(result).containsExactly(activeTeam);
    }

    @Test
    void findActiveById_shouldReturnActiveTeam() {
        Team activeTeam = TestDataFactory.createAvailableTeam().toBuilder()
                .league(league)
                .budgetId(budgetId)
                .build();

        teamRepository.save(activeTeam);

        Optional<Team> found = teamRepository.findActiveById(activeTeam.getId());

        assertThat(found).isPresent().contains(activeTeam);
    }

    @Test
    void findActiveById_shouldReturnEmptyIfDeleted() {
        Team deletedTeam = TestDataFactory.createDeletedTeam().toBuilder()
                .league(league)
                .budgetId(budgetId)
                .build();

        teamRepository.save(deletedTeam);

        Optional<Team> found = teamRepository.findActiveById(deletedTeam.getId());

        assertThat(found).isEmpty();
    }

    @Test
    void findAvailableTeams_shouldReturnTeamsWithoutManager() {
        Team teamWithManager = TestDataFactory.createTeamInLeague(league, 104L, 99L, "HC Nitra");
        Team availableTeam = TestDataFactory.createAvailableTeam().toBuilder()
                .league(league)
                .budgetId(100L)
                .build();

        teamRepository.saveAll(List.of(teamWithManager, availableTeam));

        List<Team> availableTeams = teamRepository.findAvailableTeams();

        assertThat(availableTeams).containsExactly(availableTeam);
    }

    @Test
    void findByLeagueIdAndActive_shouldReturnTeamsFromGivenLeague() {
        EuropeChampionsLeague anotherLeague = leagueRepository.save(
                TestDataFactory.createLeagueWithName("Another League_2")
        );

        Team teamInLeague = TestDataFactory.createTeamInLeague(league, 105L, budgetId, "Team A");
        Team teamInOtherLeague = TestDataFactory.createTeamInLeague(anotherLeague, 106L, 1000L, "Team B");

        teamRepository.saveAll(List.of(teamInLeague, teamInOtherLeague));

        List<Team> result = teamRepository.findByLeagueIdAndActive(league.getId());

        assertThat(result).containsExactly(teamInLeague);
    }

    @Test
    void existsByNameInLeagueAndActive_shouldReturnTrueWhenTeamExists() {
        Team team = TestDataFactory.createTeamInLeague(league, 107L, budgetId, "HC Košice");
        teamRepository.save(team);

        boolean exists = teamRepository.existsByNameInLeagueAndActive(team.getName(), league.getId());

        assertThat(exists).isTrue();
    }

    @Test
    void existsByNameInLeagueAndActive_shouldReturnFalseWhenDeleted() {
        Team deletedTeam = TestDataFactory.createDeletedTeam().toBuilder()
                .league(league)
                .budgetId(budgetId)
                .build();

        teamRepository.save(deletedTeam);

        boolean exists = teamRepository.existsByNameInLeagueAndActive(deletedTeam.getName(), league.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameInLeagueAndActive_shouldReturnFalseForNonExistingTeam() {
        boolean exists = teamRepository.existsByNameInLeagueAndActive("Nonexistent Team", league.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameInLeagueAndActiveExcludingTeam_shouldReturnFalseWhenExcluded() {
        Team team = TestDataFactory.createTeamInLeague(league, 108L, budgetId, "Excluded Team");
        teamRepository.save(team);

        boolean exists = teamRepository.existsByNameInLeagueAndActiveExcludingTeam(team.getName(), league.getId(), team.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameInLeagueAndActiveExcludingTeam_shouldReturnTrueWhenOtherConflictingTeamExists() {
        Team firstTeam = TestDataFactory.createTeamInLeague(league, 109L, budgetId, "Duplicate Name");
        Team secondTeam = TestDataFactory.createTeamInLeague(league, 110L, 1000L, "Duplicate Name");

        teamRepository.saveAll(List.of(firstTeam, secondTeam));

        boolean exists = teamRepository.existsByNameInLeagueAndActiveExcludingTeam(firstTeam.getName(), league.getId(), 99999L);

        assertThat(exists).isTrue();
    }

    @Test
    void existsByManagerIdAndActive_shouldReturnTrue_whenManagerAssignedToActiveTeam() {
        Long managerId = TestDataFactory.DEFAULT_MANAGER_ID;
        Team team = TestDataFactory.createTeamInLeague(league, managerId, budgetId, "Team With Manager");
        teamRepository.save(team);

        boolean exists = teamRepository.existsByManagerIdAndActive(managerId);

        assertThat(exists).isTrue();
    }

    @Test
    void existsByManagerIdAndActive_shouldReturnFalse_whenManagerNotAssignedToAnyActiveTeam() {
        Long managerId = TestDataFactory.DEFAULT_MANAGER_ID;

        boolean resultNoTeams = teamRepository.existsByManagerIdAndActive(managerId);
        assertThat(resultNoTeams).isFalse();

        Team deletedTeam = TestDataFactory.createDeletedTeam().toBuilder()
                .managerId(managerId)
                .league(league)
                .budgetId(budgetId)
                .build();
        teamRepository.save(deletedTeam);

        boolean resultDeleted = teamRepository.existsByManagerIdAndActive(managerId);
        assertThat(resultDeleted).isFalse();
    }
}