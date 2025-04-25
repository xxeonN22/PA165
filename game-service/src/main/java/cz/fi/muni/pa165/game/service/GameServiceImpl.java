package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.LeagueWithoutTeamsDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamWithLeagueAndManagerDto;
import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.game.api.dto.GameDetailResponseDto;
import cz.fi.muni.pa165.game.api.dto.ScheduleResponseDto;
import cz.fi.muni.pa165.game.data.model.*;
import cz.fi.muni.pa165.game.data.repository.GameRepository;
import cz.fi.muni.pa165.game.mappers.GameMapper;
import cz.fi.muni.pa165.game.mappers.SimulationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;

    private final TeamServiceClient teamServiceClient;

    private final SimulationMapper simulationMapper;

    private final GameMapper gameMapper;

    @Autowired
    public GameServiceImpl(GameRepository gameRepository, TeamServiceClient teamServiceClient,  SimulationMapper simulationMapper, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.teamServiceClient = teamServiceClient;
        this.simulationMapper = simulationMapper;
        this.gameMapper = gameMapper;
    }

    @Override
    public Game findById(Long id) {
        log.info("[GameService] : Finding game with ID: {}", id);
        return gameRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[GameService] : Game with ID {} not found", id);
                    return new ResourceNotFoundException("Game with ID " + id + " not found.");
                });
    }

    @Override
    public List<Game> findAll() {
        log.info("[GameService] : Retrieving all games");
        return gameRepository.findAll();
    }

    @Override
    public Game scheduleMatch(Game game) {
        log.info("[GameService] Scheduling new match between {} and {}", game.getFirstTeamId(), game.getSecondTeamId());

        boolean conflict = gameRepository.findAll().stream().anyMatch(existing ->
                existing.getFirstTeamId().equals(game.getFirstTeamId()) &&
                        existing.getSecondTeamId().equals(game.getSecondTeamId()) &&
                        existing.getDate().equals(game.getDate())
        );

        if (conflict) {
            log.warn("[GameService] Match already scheduled between {} and {} on {}",
                    game.getFirstTeamId(), game.getSecondTeamId(), game.getDate());
            throw new ConflictException("This match already exists at this date.");
        }

        gameRepository.save(game);
        log.info("[GameService] Match scheduled successfully with ID: {}", game.getId());
        return game;
    }

    @Override
    public void updateGameResult(Long gameId, Result result) {
        log.info("[GameService] Updating result for game ID: {}", gameId);

        Game existing = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Game with ID " + gameId + " not found."));

        if (existing.getResult() != null) {
            throw new ConflictException("Game already has a result.");
        }

        existing.setResult(result);
        gameRepository.save(existing);

        log.info("[GameService] Result updated for game ID: {}", gameId);
    }

    @Override
    public void delete(Long id) {
        log.info("[GameService] Deleting game with ID: {}", id);
        if (!gameRepository.existsById(id)) {
            log.warn("[GameService] Game with ID {} not found for deletion", id);
            throw new ResourceNotFoundException("Game with ID " + id + " not found.");
        }

        gameRepository.deleteById(id);
        log.info("[GameService] Game with ID {} deleted successfully", id);
    }

    @Override
    public List<Game> findByTeamId(Long teamId) {
        log.info("[GameService] Finding games for team ID: {}", teamId);
        return gameRepository.findByTeamId(teamId);
    }

    @Override
    public List<Game> findByLeagueAndSeason(Long leagueId, int seasonYear) {
        return gameRepository.findByLeagueIdAndSeasonYear(leagueId, seasonYear);
    }

    @Override
    public ScheduleResponseDto generateSchedule(Long leagueId, int seasonYear) {
        log.info("[GameService] Generating schedule for leagueId={} and seasonYear={}", leagueId, seasonYear);

        List<TeamWithLeagueAndManagerDto> teams = teamServiceClient.getTeamsByLeague(leagueId).getData();
        EuropeChampionsLeagueDto fullLeague = teamServiceClient.getLeagueById(leagueId).getData();

        if (fullLeague == null) {
            log.warn("[GameService] League with ID {} not found", leagueId);
            throw new ResourceNotFoundException("League with ID " + leagueId + " not found.");
        }
        LeagueWithoutTeamsDto leagueShort = LeagueWithoutTeamsDto.builder()
                .id(fullLeague.getId())
                .name(fullLeague.getName())
                .country(fullLeague.getCountry())
                .build();

        List<Game> games = new ArrayList<>();
        for (int i = 0; i < teams.size(); i++) {
            for (int j = i + 1; j < teams.size(); j++) {
                Long teamA = teams.get(i).getTeam().getId();
                Long teamB = teams.get(j).getTeam().getId();

                Game game = Game.builder()
                        .leagueId(leagueId)
                        .seasonYear(seasonYear)
                        .firstTeamId(teamA)
                        .secondTeamId(teamB)
                        .date(LocalDateTime.now().plusDays(games.size() + 1))
                        .result(null)
                        .build();

                gameRepository.save(game);
                games.add(game);
            }
        }

        List<GameDetailResponseDto> gameSummaries = games.stream()
                .map(gameMapper::toSummaryDto)
                .toList();

        return ScheduleResponseDto.builder()
                .league(leagueShort)
                .seasonYear(seasonYear)
                .games(gameSummaries)
                .build();
    }

    @Override
    public Game simulateMatch(Long matchId) {
        log.info("[GameService] Simulating match with ID: {}", matchId);

        Game game = gameRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Game with ID " + matchId + " not found."));

        if (game.getResult() != null) {
            throw new ConflictException("Game with ID " + matchId + " already has a result.");
        }

        TeamPlayersStatsResponseDto firstTeamStats = teamServiceClient.getTeamRosterWithStats(game.getFirstTeamId()).getData();
        TeamPlayersStatsResponseDto secondTeamStats = teamServiceClient.getTeamRosterWithStats(game.getSecondTeamId()).getData();

        TeamStats firstTeam = simulationMapper.toTeamStats(firstTeamStats);
        TeamStats secondTeam = simulationMapper.toTeamStats(secondTeamStats);

        int firstRating = calculateTeamRating(firstTeam);
        int secondRating = calculateTeamRating(secondTeam);

        Result result = generateResult(firstRating, secondRating);
        game.setResult(result);
        gameRepository.save(game);

        log.info("[GameService] Simulation complete for game ID: {} → {}", matchId, result);
        return game;
    }

    @Override
    public List<Game> findUpcomingByLeagueAndSeason(Long leagueId, int seasonYear) {
        return gameRepository.findUpcomingByLeagueAndSeason(leagueId, seasonYear);
    }

    @Override
    public List<Game> findUpcomingByLeagueSeasonAndTeam(Long leagueId, int seasonYear, Long teamId) {
        return gameRepository.findUpcomingByLeagueSeasonAndTeam(leagueId, seasonYear, teamId);
    }

    private int calculateTeamRating(TeamStats team) {
        return team.getPlayers().stream()
                .mapToInt(PlayerStats::getStrength)
                .sum();
    }

    private Result generateResult(int firstRating, int secondRating) {
        Random random = new Random();

        double total = firstRating + secondRating;
        double firstChance = (double) firstRating / total;
        double secondChance = (double) secondRating / total;

        int firstScore = (int) Math.round(firstChance * 5 + random.nextGaussian());
        int secondScore = (int) Math.round(secondChance * 5 + random.nextGaussian());

        firstScore = Math.max(0, firstScore);
        secondScore = Math.max(0, secondScore);

        GameResult gameResult;
        if (firstScore > secondScore) gameResult = GameResult.TEAM_ONE_WINS;
        else if (secondScore > firstScore) gameResult = GameResult.TEAM_TWO_WINS;
        else gameResult = GameResult.DRAW;

        return Result.builder()
                .firstTeamScore(firstScore)
                .secondTeamScore(secondScore)
                .result(gameResult)
                .build();
    }
}