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
    private EuropeChampionsLeagueRepository europeChampionsLeagueRepository;

    private Team team;
    private EuropeChampionsLeague league;
    private final Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;

    @BeforeEach
    void setUp() {
        this.team = TestDataFactory.createTeam(TestDataFactory.DEFAULT_TEAM_NAME);
        this.league = TestDataFactory.createLeague();
    }

    @Test
    void saveAndFindById_shouldReturnSavedTeam() {
        europeChampionsLeagueRepository.save(league);

        team.setManagerId(100L);
        team.setLeague(league);
        team.setBudgetId(budgetId);
        teamRepository.save(team);

        Optional<Team> found = teamRepository.findById(team.getId());

        assertThat(found).isPresent().contains(team);
    }

    @Test
    void findById_shouldReturnEmptyIfNotExists() {
        Long nonExistentTeamId = 1000L;

        Optional<Team> result = teamRepository.findById(nonExistentTeamId);
        assertThat(result).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllTeams() {
        Long teamOneBudgetId = 99L;
        Long teamTwoBudgetId = 100L;

        europeChampionsLeagueRepository.save(league);

        Team team2 = team.toBuilder().name("HC Slovan Bratislava").build();

        team.setManagerId(100L);
        team.setLeague(league);
        team.setBudgetId(teamOneBudgetId);

        team2.setManagerId(200L);
        team2.setLeague(league);
        team2.setBudgetId(teamTwoBudgetId);

        teamRepository.save(team);
        teamRepository.save(team2);

        List<Team> result = teamRepository.findAll();

        assertThat(result).containsExactlyInAnyOrder(team, team2);
    }

    @Test
    void delete_shouldRemoveTeam() {
        europeChampionsLeagueRepository.save(league);

        team.setManagerId(100L);
        team.setLeague(league);
        team.setBudgetId(budgetId);

        teamRepository.save(team);

        teamRepository.deleteById(team.getId());

        assertThat(teamRepository.findById(team.getId())).isEmpty();
    }
}