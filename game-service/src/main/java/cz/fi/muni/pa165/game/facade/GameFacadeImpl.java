package cz.fi.muni.pa165.game.facade;

import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.data.model.*;
import cz.fi.muni.pa165.game.mappers.GameMapper;
import cz.fi.muni.pa165.game.service.GameService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class GameFacadeImpl implements GameFacade {

    private final GameService gameService;
    private final GameMapper gameMapper;

    @Autowired
    public GameFacadeImpl(GameService gameService, GameMapper gameMapper) {
        this.gameService = gameService;
        this.gameMapper = gameMapper;
    }

    @Override
    public GameDetailResponseDto findById(UUID id) {
        log.info("[GameFacade] Getting game by ID: {}", id);
        Game game = gameService.findById(id);
        return gameMapper.toDetailDto(game);
    }

    @Override
    public List<GameDetailResponseDto> findAllSummaries() {
        return gameService.findAll().stream()
                .map(gameMapper::toDetailDto)
                .collect(Collectors.toList());
    }

    @Override
    public GameDetailResponseDto scheduleMatch(ScheduleMatchRequestDto request) {
        log.info("[GameFacade] Scheduling match: {}", request);

        Game game = Game.builder()
                .id(UUID.randomUUID())
                .firstTeamId(request.getFirstTeamId())
                .secondTeamId(request.getSecondTeamId())
                .date(request.getScheduledTime())
                .leagueId(request.getLeagueId())
                .seasonYear(request.getSeasonYear() != null ? request.getSeasonYear() : Year.now().getValue())
                .build();

        Game scheduled = gameService.scheduleMatch(game);
        return gameMapper.toSummaryDto(scheduled);
    }

    @Override
    public GameDetailResponseDto updateGameResult(UUID id, UpdateResultRequestDto dto) {
        log.info("[GameFacade] Updating result for game ID: {}", id);
        Result result = gameMapper.toEntity(dto.getResult());
        gameService.updateGameResult(id, result);

        Game updatedGame = gameService.findById(id);
        return gameMapper.toSummaryDto(updatedGame);
    }

    @Override
    public void delete(UUID id) {
        log.info("[GameFacade] Deleting game with ID: {}", id);
        gameService.delete(id);
    }

    @Override
    public List<GameDetailResponseDto> findGameHistoryByTeamId(UUID teamId) {
        List<Game> games = gameService.findByTeamId(teamId);
        return games.stream()
                .map(gameMapper::toDetailDto)
                .collect(Collectors.toList());
    }

    @Override
    public ScheduleResponseDto generateSchedule(ScheduleRequestDto request) {
        log.info("[GameFacade] Generating schedule for leagueId={} seasonYear={}",
                request.getLeagueId(), request.getSeasonYear());

        return gameService.generateSchedule(request.getLeagueId(), request.getSeasonYear());
    }

    @Override
    public List<GameDetailResponseDto> findGameSummariesByLeagueAndSeason(UUID leagueId, int seasonYear) {
        List<Game> games = gameService.findByLeagueAndSeason(leagueId, seasonYear);
        return games.stream()
                .map(gameMapper::toDetailDto)
                .collect(Collectors.toList());
    }

    @Override
    public GameDetailResponseDto simulateMatch(UUID matchId) {
        log.info("[GameFacade] Simulating match with ID: {}", matchId);
        Game simulated = gameService.simulateMatch(matchId);
        return gameMapper.toDetailDto(simulated);
    }

    @Override
    public List<GameDetailResponseDto> getUpcomingMatchesForTeam(RetrieveUpcomingMatchesRequestDto dto) {
        List<Game> games = gameService.findUpcomingByLeagueSeasonAndTeam(dto.getLeagueId(), dto.getSeasonYear(), dto.getTeamId());
        return games.stream().map(gameMapper::toDetailDto).toList();
    }

    @Override
    public List<GameDetailResponseDto> getUpcomingMatchesForLeague(RetrieveUpcomingMatchesRequestDto dto) {
        List<Game> games = gameService.findUpcomingByLeagueAndSeason(dto.getLeagueId(), dto.getSeasonYear());
        return games.stream().map(gameMapper::toDetailDto).toList();
    }
}