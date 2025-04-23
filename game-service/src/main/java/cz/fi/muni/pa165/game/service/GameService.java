package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.game.api.dto.ScheduleResponseDto;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;

import java.util.List;

/**
 * Service interface for managing games, including scheduling, updating results,
 * retrieving game data, simulation, and filtering upcoming matches.
 */
public interface GameService {

    /**
     * Finds a game by its unique ID.
     *
     * @param id the ID of the game
     * @return the found game
     */
    Game findById(Long id);

    /**
     * Retrieves all games.
     *
     * @return list of all games
     */
    List<Game> findAll();

    /**
     * Finds all games for a specific team.
     *
     * @param teamId the ID of the team
     * @return list of games involving the team
     */
    List<Game> findByTeamId(Long teamId);

    /**
     * Finds games for a specific league and season year.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the season year
     * @return list of games in the league and season
     */
    List<Game> findByLeagueAndSeason(Long leagueId, int seasonYear);

    /**
     * Schedules a new match.
     *
     * @param game the game to schedule
     * @return the scheduled game
     */
    Game scheduleMatch(Game game);

    /**
     * Updates the result of an existing game.
     *
     * @param gameId the ID of the game
     * @param result the result to apply
     */
    void updateGameResult(Long gameId, Result result);

    /**
     * Deletes a game by its ID.
     *
     * @param id the ID of the game to delete
     */
    void delete(Long id);

    /**
     * Generates a match schedule for a specific league and season.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the season year
     * @return schedule response containing all planned games
     */
    ScheduleResponseDto generateSchedule(Long leagueId, int seasonYear);

    /**
     * Simulates a match and returns the updated game result.
     *
     * @param matchId the ID of the match to simulate
     * @return the simulated game with updated result
     */
    Game simulateMatch(Long matchId);

    /**
     * Retrieves upcoming games for a league and season.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the season year
     * @return list of upcoming games
     */
    List<Game> findUpcomingByLeagueAndSeason(Long leagueId, int seasonYear);

    /**
     * Retrieves upcoming games for a league, season, and a specific team.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the season year
     * @param teamId     the ID of the team
     * @return list of upcoming games for the given team in the league and season
     */
    List<Game> findUpcomingByLeagueSeasonAndTeam(Long leagueId, int seasonYear, Long teamId);
}