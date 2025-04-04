package cz.fi.muni.pa165.game.facade;

import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;
import cz.fi.muni.pa165.game.mappers.GameMapper;
import cz.fi.muni.pa165.game.service.GameService;
import cz.fi.muni.pa165.game.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameFacadeImplTest {

    @Mock
    private GameService gameService;
    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private GameFacadeImpl gameFacade;

    private Game game;
    private GameDetailResponseDto detailDto;

    @BeforeEach
    void setUp() {
        game = TestDataFactory.createGame();
        detailDto = TestDataFactory.createGameDetailResponseDto();
    }

    @Test
    void findById_shouldReturnMappedDto() {
        when(gameService.findById(game.getId())).thenReturn(game);
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        GameDetailResponseDto result = gameFacade.findById(game.getId());

        assertThat(result).isEqualTo(detailDto);
    }

    @Test
    void findAllSummaries_shouldReturnListOfDtos() {
        when(gameService.findAll()).thenReturn(List.of(game));
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        List<GameDetailResponseDto> result = gameFacade.findAllSummaries();

        assertThat(result).containsExactly(detailDto);
    }

    @Test
    void scheduleMatch_shouldMapRequestToGameAndReturnSummary() {
        ScheduleMatchRequestDto request = TestDataFactory.createScheduleMatchRequestDto();
        Game scheduledGame = game.toBuilder().id(UUID.randomUUID()).build();
        GameDetailResponseDto summary = mock(GameDetailResponseDto.class);

        when(gameService.scheduleMatch(any())).thenReturn(scheduledGame);
        when(gameMapper.toSummaryDto(scheduledGame)).thenReturn(summary);

        GameDetailResponseDto result = gameFacade.scheduleMatch(request);

        assertThat(result).isEqualTo(summary);
        verify(gameService).scheduleMatch(any(Game.class));
    }

    @Test
    void updateGameResult_shouldCallServiceAndReturnUpdatedSummary() {
        UUID gameId = game.getId();
        ResultDto resultDto = TestDataFactory.createResultDto();
        UpdateResultRequestDto requestDto = UpdateResultRequestDto.builder().result(resultDto).build();
        Result result = TestDataFactory.createResult();
        Game updatedGame = game.toBuilder().result(result).build();
        GameDetailResponseDto summaryDto = mock(GameDetailResponseDto.class);

        when(gameMapper.toEntity(resultDto)).thenReturn(result);
        when(gameService.findById(gameId)).thenReturn(updatedGame);
        when(gameMapper.toSummaryDto(updatedGame)).thenReturn(summaryDto);

        GameDetailResponseDto resultSummary = gameFacade.updateGameResult(gameId, requestDto);

        assertThat(resultSummary).isEqualTo(summaryDto);
        verify(gameService).updateGameResult(gameId, result);
    }

    @Test
    void delete_shouldDelegateToService() {
        gameFacade.delete(game.getId());
        verify(gameService).delete(game.getId());
    }

    @Test
    void findGameHistoryByTeamId_shouldReturnMappedGames() {
        when(gameService.findByTeamId(game.getFirstTeamId())).thenReturn(List.of(game));
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        List<GameDetailResponseDto> result = gameFacade.findGameHistoryByTeamId(game.getFirstTeamId());

        assertThat(result).containsExactly(detailDto);
    }

    @Test
    void generateSchedule_shouldReturnServiceResponse() {
        ScheduleRequestDto request = TestDataFactory.createScheduleRequestDto();
        ScheduleResponseDto responseDto = mock(ScheduleResponseDto.class);

        when(gameService.generateSchedule(request.getLeagueId(), request.getSeasonYear())).thenReturn(responseDto);

        ScheduleResponseDto result = gameFacade.generateSchedule(request);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findGameSummariesByLeagueAndSeason_shouldReturnMappedDtos() {
        when(gameService.findByLeagueAndSeason(game.getLeagueId(), game.getSeasonYear())).thenReturn(List.of(game));
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        List<GameDetailResponseDto> result = gameFacade.findGameSummariesByLeagueAndSeason(
                game.getLeagueId(), game.getSeasonYear()
        );

        assertThat(result).containsExactly(detailDto);
    }

    @Test
    void simulateMatch_shouldReturnMappedSimulatedGame() {
        when(gameService.simulateMatch(game.getId())).thenReturn(game);
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        GameDetailResponseDto result = gameFacade.simulateMatch(game.getId());

        assertThat(result).isEqualTo(detailDto);
    }

    @Test
    void getUpcomingMatchesForTeam_shouldMapListFromService() {
        RetrieveUpcomingMatchesRequestDto dto = TestDataFactory.createRetrieveUpcomingMatchesRequestDto(game.getFirstTeamId());
        when(gameService.findUpcomingByLeagueSeasonAndTeam(dto.getLeagueId(), dto.getSeasonYear(), dto.getTeamId())).thenReturn(List.of(game));
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        List<GameDetailResponseDto> result = gameFacade.getUpcomingMatchesForTeam(dto);

        assertThat(result).containsExactly(detailDto);
    }

    @Test
    void getUpcomingMatchesForLeague_shouldMapListFromService() {
        RetrieveUpcomingMatchesRequestDto dto = TestDataFactory.createRetrieveUpcomingMatchesRequestDto(null);
        when(gameService.findUpcomingByLeagueAndSeason(dto.getLeagueId(), dto.getSeasonYear())).thenReturn(List.of(game));
        when(gameMapper.toDetailDto(game)).thenReturn(detailDto);

        List<GameDetailResponseDto> result = gameFacade.getUpcomingMatchesForLeague(dto);

        assertThat(result).containsExactly(detailDto);
    }
}