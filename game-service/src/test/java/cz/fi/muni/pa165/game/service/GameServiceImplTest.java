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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
        Long id = 1L;
        when(gameRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.findById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void scheduleMatch_uniqueGame_savesAndReturnsGame() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.matchAlreadyExists(any(), any() ,any())).thenReturn(false);
        gameService.scheduleMatch(game);
        verify(gameRepository).save(game);
    }

    @Test
    void scheduleMatch_conflictingGame_throwsException() {
        Game game = TestDataFactory.createGame();
        when(gameRepository.matchAlreadyExists(
                game.getFirstTeamId(), game.getSecondTeamId(), game.getDate()))
        .thenReturn(true);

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
        Long id = 1L;
        when(gameRepository.existsById(id)).thenReturn(true);

        gameService.delete(id);

        verify(gameRepository).deleteById(id);
    }

    @Test
    void delete_nonExistingGame_throwsException() {
        Long id = 1L;
        when(gameRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> gameService.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void generateSchedule_validLeague_generatesCorrectSchedule() {
        Long leagueId = TestDataFactory.LEAGUE_ID;
        int seasonYear = 2025;

        TeamWithLeagueAndManagerDto team1 = TeamWithLeagueAndManagerDto.builder()
                .team(BaseTeamDto.builder().id(1L).name("Team A").budget(BigDecimal.valueOf(1_000_000)).build())
                .build();

        TeamWithLeagueAndManagerDto team2 = TeamWithLeagueAndManagerDto.builder()
                .team(BaseTeamDto.builder().id(2L).name("Team B").budget(BigDecimal.valueOf(1_000_000)).build())
                .build();

        EuropeChampionsLeagueDto league = EuropeChampionsLeagueDto.builder()
                .id(leagueId).name("Liga").country("SK").build();

        when(teamServiceClient.getTeamsByLeague(leagueId))
                .thenReturn(ApiResponseDto.ok("Teams", List.of(team1, team2)));
        when(teamServiceClient.getLeagueById(leagueId))
                .thenReturn(ApiResponseDto.ok("League", league));

        gameService.generateSchedule(leagueId, seasonYear);

        var captor = ArgumentCaptor.forClass(List.class);
        verify(gameRepository).saveAll(captor.capture());
        List<Game> savedGames = captor.getValue();
        assertEquals(1, savedGames.size(), "Expected exactly one game to be saved");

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