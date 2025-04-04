package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.game.api.dto.ScheduleResponseDto;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for managing games, including scheduling, updating results,
 * retrieving game data, simulation, and filtering upcoming matches.
 */
public interface GameService {

    /**
     * Finds a game by its unique ID.
     *
     * @param id the UUID of the game
     * @return the found game
     */
    Game findById(UUID id);

    /**
     * Retrieves all games.
     *
     * @return list of all games
     */
    List<Game> findAll();

    /**
     * Finds all games for a specific team.
     *
     * @param teamId the UUID of the team
     * @return list of games involving the team
     */
    List<Game> findByTeamId(UUID teamId);

    /**
     * Finds games for a specific league and season year.
     *
     * @param leagueId   the UUID of the league
     * @param seasonYear the season year
     * @return list of games in the league and season
     */
    List<Game> findByLeagueAndSeason(UUID leagueId, int seasonYear);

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
     * @param gameId the UUID of the game
     * @param result the result to apply
     */
    void updateGameResult(UUID gameId, Result result);

    /**
     * Deletes a game by its ID.
     *
     * @param id the UUID of the game to delete
     */
    void delete(UUID id);

    /**
     * Generates a match schedule for a specific league and season.
     *
     * @param leagueId   the UUID of the league
     * @param seasonYear the season year
     * @return schedule response containing all planned games
     */
    ScheduleResponseDto generateSchedule(UUID leagueId, int seasonYear);

    /**
     * Simulates a match and returns the updated game result.
     *
     * @param matchId the UUID of the match to simulate
     * @return the simulated game with updated result
     */
    Game simulateMatch(UUID matchId);

    /**
     * Retrieves upcoming games for a league and season.
     *
     * @param leagueId   the UUID of the league
     * @param seasonYear the season year
     * @return list of upcoming games
     */
    List<Game> findUpcomingByLeagueAndSeason(UUID leagueId, int seasonYear);

    /**
     * Retrieves upcoming games for a league, season, and a specific team.
     *
     * @param leagueId   the UUID of the league
     * @param seasonYear the season year
     * @param teamId     the UUID of the team
     * @return list of upcoming games for the given team in the league and season
     */
    List<Game> findUpcomingByLeagueSeasonAndTeam(UUID leagueId, int seasonYear, UUID teamId);
}