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

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private EuropeChampionsLeagueRepository leagueRepository;

    private EuropeChampionsLeague league;
    private final Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;

    @BeforeEach
    void setUp() {
        this.league = TestDataFactory.createActiveLeague();
        leagueRepository.save(league);
    }

    @Test
    void saveAndFindById_shouldReturnSavedTeam() {
        Team team = TestDataFactory.createTeamInLeague(league, 100L, budgetId, TestDataFactory.DEFAULT_TEAM_NAME);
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
        Team team1 = TestDataFactory.createTeamInLeague(league, 100L, 99L, "HC Košice");
        Team team2 = TestDataFactory.createTeamInLeague(league, 200L, 100L, "HC Slovan Bratislava");

        teamRepository.saveAll(List.of(team1, team2));

        List<Team> result = teamRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(team1, team2);
    }

    @Test
    void delete_shouldRemoveTeam() {
        Team team = TestDataFactory.createTeamInLeague(league, 100L, budgetId, TestDataFactory.DEFAULT_TEAM_NAME);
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
                .budgetId(100L)
                .build();

        teamRepository.saveAll(List.of(activeTeam, deletedTeam));

        List<Team> result = teamRepository.findAllActive();

        assertThat(result).containsExactly(activeTeam);
    }

    @Test
    void findActiveById_shouldReturnActiveTeam() {
        Team team = TestDataFactory.createAvailableTeam().toBuilder()
                .league(league)
                .budgetId(budgetId)
                .build();

        teamRepository.save(team);

        Optional<Team> found = teamRepository.findActiveById(team.getId());

        assertThat(found).isPresent().contains(team);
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
        Team teamWithManager = TestDataFactory.createTeamInLeague(league, 123L, 99L, "HC Nitra");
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
        EuropeChampionsLeague anotherLeague = TestDataFactory.createOtherLeague();
        leagueRepository.save(anotherLeague);

        Team teamInLeague = TestDataFactory.createTeamInLeague(league, 100L, budgetId, "Team A");
        Team teamInOtherLeague = TestDataFactory.createTeamInLeague(anotherLeague, 200L, 999L, "Team B");

        teamRepository.saveAll(List.of(teamInLeague, teamInOtherLeague));

        List<Team> result = teamRepository.findByLeagueIdAndActive(league.getId());

        assertThat(result).containsExactly(teamInLeague);
    }

    @Test
    void existsByNameInLeagueAndActive_shouldReturnTrueWhenTeamExists() {
        Team team = TestDataFactory.createTeamInLeague(league, 100L, budgetId, TestDataFactory.DEFAULT_TEAM_NAME);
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
        Team team = TestDataFactory.createTeamInLeague(league, 100L, budgetId, TestDataFactory.DEFAULT_TEAM_NAME);
        teamRepository.save(team);

        boolean exists = teamRepository.existsByNameInLeagueAndActiveExcludingTeam(team.getName(), league.getId(), team.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void existsByNameInLeagueAndActiveExcludingTeam_shouldReturnTrueWhenOtherConflictingTeamExists() {
        Team team = TestDataFactory.createTeamInLeague(league, 100L, budgetId, TestDataFactory.DEFAULT_TEAM_NAME);
        teamRepository.save(team);

        Team conflictingTeam = TestDataFactory.createTeamInLeague(league, 200L, 999L, TestDataFactory.DEFAULT_TEAM_NAME);
        teamRepository.save(conflictingTeam);

        boolean exists = teamRepository.existsByNameInLeagueAndActiveExcludingTeam(team.getName(), league.getId(), 9999L);

        assertThat(exists).isTrue();
    }
}