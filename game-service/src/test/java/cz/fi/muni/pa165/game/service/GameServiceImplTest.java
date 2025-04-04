package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.game.api.dto.GameDetailResponseDto;
import cz.fi.muni.pa165.game.api.dto.ScheduleResponseDto;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;
import cz.fi.muni.pa165.game.data.repository.GameRepository;
import cz.fi.muni.pa165.game.mappers.GameMapper;
import cz.fi.muni.pa165.game.mappers.SimulationMapper;
import cz.fi.muni.pa165.game.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    @Mock
    private GameRepository gameRepository;
    @Mock
    private TeamServiceClient teamServiceClient;
    @Mock
    private SimulationMapper simulationMapper;
    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private GameServiceImpl gameService;

    @Test
    void findById_existingGame_returnsGame() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));

        Game result = gameService.findById(game.getId());

        assertThat(result).isEqualTo(game);
    }

    @Test
    void findById_nonExistingGame_throwsException() {
        UUID id = UUID.randomUUID();
        when(gameRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.findById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void scheduleMatch_uniqueGame_savesAndReturnsGame() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.findAll()).thenReturn(Collections.emptyList());

        Game result = gameService.scheduleMatch(game);

        verify(gameRepository).save(game);
        assertThat(result).isEqualTo(game);
    }

    @Test
    void scheduleMatch_conflictingGame_throwsException() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.findAll()).thenReturn(List.of(game));

        assertThatThrownBy(() -> gameService.scheduleMatch(game))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void updateGameResult_validUpdate_savesResult() {
        Game game = TestDataFactory.createGame();
        game.setResult(null);
        Result newResult = TestDataFactory.createResult();

        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));

        gameService.updateGameResult(game.getId(), newResult);

        verify(gameRepository).save(game);
        assertThat(game.getResult()).isEqualTo(newResult);
    }

    @Test
    void updateGameResult_alreadyHasResult_throwsConflict() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));

        assertThatThrownBy(() -> gameService.updateGameResult(game.getId(), TestDataFactory.createResult()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void delete_existingGame_deletesSuccessfully() {
        UUID id = UUID.randomUUID();
        when(gameRepository.existsById(id)).thenReturn(true);

        gameService.delete(id);

        verify(gameRepository).delete(id);
    }

    @Test
    void delete_nonExistingGame_throwsException() {
        UUID id = UUID.randomUUID();
        when(gameRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> gameService.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void generateSchedule_validLeague_generatesCorrectSchedule() {
        UUID leagueId = TestDataFactory.LEAGUE_ID;
        int seasonYear = 2025;

        TeamWithLeagueAndManagerDto team1 = TeamWithLeagueAndManagerDto.builder()
                .team(BaseTeamDto.builder().id(UUID.randomUUID()).name("Team A").budget(1_000_000f).build())
                .build();

        TeamWithLeagueAndManagerDto team2 = TeamWithLeagueAndManagerDto.builder()
                .team(BaseTeamDto.builder().id(UUID.randomUUID()).name("Team B").budget(1_000_000f).build())
                .build();

        EuropeChampionsLeagueDto league = EuropeChampionsLeagueDto.builder()
                .id(leagueId).name("Liga").country("SK").build();

        when(teamServiceClient.getTeamsByLeague(leagueId))
                .thenReturn(ApiResponseDto.ok("Teams", List.of(team1, team2)));
        when(teamServiceClient.getLeagueById(leagueId))
                .thenReturn(ApiResponseDto.ok("League", league));
        when(gameMapper.toSummaryDto(any())).thenReturn(mock(GameDetailResponseDto.class));

        ScheduleResponseDto result = gameService.generateSchedule(leagueId, seasonYear);

        verify(gameRepository, times(1)).save(any(Game.class));
        assertThat(result.getGames()).hasSize(1);
    }

    @Test
    void simulateMatch_gameWithoutResult_generatesAndSavesResult() {
        Game game = TestDataFactory.createGame().toBuilder().result(null).build();

        TeamPlayersStatsResponseDto firstStats = mock(TeamPlayersStatsResponseDto.class);
        TeamPlayersStatsResponseDto secondStats = mock(TeamPlayersStatsResponseDto.class);

        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));
        when(teamServiceClient.getTeamRosterWithStats(game.getFirstTeamId()))
                .thenReturn(ApiResponseDto.ok("OK", firstStats));
        when(teamServiceClient.getTeamRosterWithStats(game.getSecondTeamId()))
                .thenReturn(ApiResponseDto.ok("OK", secondStats));
        when(simulationMapper.toTeamStats(any())).thenReturn(TestDataFactory.createTeamStats());

        Game result = gameService.simulateMatch(game.getId());

        assertThat(result.getResult()).isNotNull();
        verify(gameRepository).save(result);
    }

    @Test
    void simulateMatch_gameAlreadyHasResult_throwsConflict() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.findById(game.getId())).thenReturn(Optional.of(game));

        assertThatThrownBy(() -> gameService.simulateMatch(game.getId()))
                .isInstanceOf(ConflictException.class);
    }
}