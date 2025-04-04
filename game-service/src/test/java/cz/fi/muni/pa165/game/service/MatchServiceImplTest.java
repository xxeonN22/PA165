package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.game.TestDataFactory;
import cz.fi.muni.pa165.game.data.model.Match;
import cz.fi.muni.pa165.game.data.repository.MatchRepository;
import cz.fi.muni.pa165.game.exceptions.EmptyTeamException;
import cz.fi.muni.pa165.game.exceptions.InsufficientTeamsToGenerateScheduleException;
import cz.fi.muni.pa165.game.exceptions.OverlappingMatchException;
import cz.fi.muni.pa165.game.integration.TeamService;
import cz.fi.muni.pa165.game.utils.prediction.AverageStrengthPredictionStrategy;
import cz.fi.muni.pa165.game.utils.prediction.MatchPredictionStrategy;
import cz.fi.muni.pa165.game.utils.schedule.RoundRobinMatchStrategy;
import cz.fi.muni.pa165.game.utils.schedule.ScheduleGenerationStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceImplTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private TeamService teamService;

    @InjectMocks
    private MatchServiceImpl matchService;

    @Mock
    private ScheduleGenerationStrategy scheduleGenerationStrategy = Mockito.mock(RoundRobinMatchStrategy.class);

    @Mock
    private MatchPredictionStrategy matchPredictionStrategy = Mockito.mock(AverageStrengthPredictionStrategy.class);


    @Test
    void createMatch_validInput_createsMatchSuccessfully() {
        Match match = TestDataFactory.createMatch(
                TestDataFactory.TEAM_ONE_ID,
                TestDataFactory.TEAM_TWO_ID,
                TestDataFactory.LEAGUE_ID,
                false
        );
        when(matchRepository.save(match)).thenReturn(match);

        Match createdMatch = matchService.createMatch(match);
        assertNotNull(createdMatch);
        Assertions.assertEquals(match, createdMatch);
        verify(matchRepository, times(1)).save(match);
    }

    @Test
    void createMatch_overlappingMatch_throwsException() {
        Match match = TestDataFactory.createMatch(
                TestDataFactory.TEAM_ONE_ID,
                TestDataFactory.TEAM_TWO_ID,
                TestDataFactory.LEAGUE_ID,
                false
        );
        when(matchRepository.existsOnTheSameDateForEitherTeam(match)).thenReturn(true);

        assertThrows(OverlappingMatchException.class, () -> matchService.createMatch(match));
        verify(matchRepository, never()).save(match);
    }


    @Test
    void findMatch_matchExists_returnsMatch() {
        Match match = TestDataFactory.createMatch(
                TestDataFactory.TEAM_ONE_ID,
                TestDataFactory.TEAM_TWO_ID,
                TestDataFactory.LEAGUE_ID,
                false
        );
        when(matchRepository.findById(Mockito.any())).thenReturn(match);
        Match foundMatch = matchService.findMatch(match.getId());
        assertNotNull(foundMatch);
        Assertions.assertEquals(match, foundMatch);
        verify(matchRepository, times(1)).findById(match.getId());
    }


    @Test
    void generateMatchSchedule_validStrategyAndLeague_generatesAndSavesSchedule() {
        UUID leagueId = UUID.randomUUID();
        int year = LocalDate.now().getYear();

        TeamSimpleResponseDto team1 = TestDataFactory.createTeamSimpleResponseDto(
                TestDataFactory.TEAM_ONE_ID,
                "HC Košice"
        );
        TeamSimpleResponseDto team2 = TestDataFactory.createTeamSimpleResponseDto(
                TestDataFactory.TEAM_TWO_ID,
                "HC Slovan Bratislava"
        );
        Match match = TestDataFactory.createMatch(
                TestDataFactory.TEAM_ONE_ID,
                TestDataFactory.TEAM_TWO_ID,
                TestDataFactory.LEAGUE_ID,
                false
        );
        List<TeamSimpleResponseDto> teams = List.of(team1, team2);
        List<Match> generatedMatches = List.of(match);

        when(teamService.getTeamsByLeague(leagueId)).thenReturn(teams);
        when(scheduleGenerationStrategy.generateSchedule(Set.of(team1.getId(), team2.getId()), year, leagueId))
                .thenReturn(generatedMatches);
        when(matchRepository.saveAll(generatedMatches)).thenReturn(generatedMatches);

        List<Match> result = matchService.generateMatchSchedule(scheduleGenerationStrategy, leagueId, year);

        assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(generatedMatches, result);

        verify(teamService, times(1)).getTeamsByLeague(leagueId);
        verify(scheduleGenerationStrategy, times(1))
                .generateSchedule(Set.of(team1.getId(), team2.getId()), year, leagueId);
        verify(matchRepository, times(1)).saveAll(generatedMatches);
    }

    @Test
    void generateMatchSchedule_emptyTeamsList_throwsInsufficientTeamsToGenerateScheduleException() {
        UUID leagueId = UUID.randomUUID();
        int year = LocalDate.now().getYear();

        when(teamService.getTeamsByLeague(leagueId)).thenReturn(List.of());

        assertThrows(InsufficientTeamsToGenerateScheduleException.class, () ->
                matchService.generateMatchSchedule(scheduleGenerationStrategy, leagueId, year)
        );
    }

    @Test
    void simulateMatch_teamHasNoPlayers_throwsEmptyTeamException() {
        UUID teamOneId = UUID.randomUUID();
        UUID teamTwoId = UUID.randomUUID();

        when(teamService.getPlayersStatsByTeam(teamOneId)).thenReturn(
                TestDataFactory.createTeamPlayersStatsResponseDto(
                        UUID.fromString(TestDataFactory.TEAM_ONE_ID),
                        List.of()
                )
        );
        when(teamService.getPlayersStatsByTeam(teamTwoId)).thenReturn(
                TestDataFactory.createTeamPlayersStatsResponseDto(
                        UUID.fromString(TestDataFactory.TEAM_TWO_ID),
                        List.of()
                )
        );

        assertThrows(EmptyTeamException.class, () ->
                matchService.simulateMatch(matchPredictionStrategy, teamOneId, teamTwoId)
        );

        // Verifying interactions
        verify(teamService, times(1)).getPlayersStatsByTeam(teamOneId);
        verify(teamService, times(1)).getPlayersStatsByTeam(teamTwoId);
        verify(matchPredictionStrategy, never()).predictMatch(anyList(), anyList());
    }

}