package cz.fi.muni.pa165.game.facade;

import cz.fi.muni.pa165.game.api.dto.*;

import java.util.List;
import java.util.UUID;

/**
 * Facade interface for handling game-related operations such as scheduling, updating results,
 * retrieving game data, simulating matches, and generating schedules.
 */
public interface GameFacade {

    /**
     * Retrieves detailed information about a game by its ID.
     *
     * @param id the UUID of the game
     * @return the game details
     */
    GameDetailResponseDto findById(UUID id);

    /**
     * Retrieves a list of all game summaries.
     *
     * @return list of game summaries
     */
    List<GameDetailResponseDto> findAllSummaries();

    /**
     * Schedules a new match between two teams.
     *
     * @param request the match scheduling request
     * @return summary of the scheduled match
     */
    GameDetailResponseDto scheduleMatch(ScheduleMatchRequestDto request);

    /**
     * Updates the result of an existing match.
     *
     * @param id  the UUID of the match
     * @param dto the result update request
     * @return updated summary of the game
     */
    GameDetailResponseDto updateGameResult(UUID id, UpdateResultRequestDto dto);

    /**
     * Deletes a game by its ID.
     *
     * @param id the UUID of the game to delete
     */
    void delete(UUID id);

    /**
     * Retrieves the game history for a specific team.
     *
     * @param teamId the UUID of the team
     * @return list of detailed past games for the team
     */
    List<GameDetailResponseDto> findGameHistoryByTeamId(UUID teamId);

    /**
     * Generates a full schedule of matches based on league and season info.
     *
     * @param request the schedule generation request
     * @return the generated schedule
     */
    ScheduleResponseDto generateSchedule(ScheduleRequestDto request);

    /**
     * Retrieves game summaries for a given league and season year.
     *
     * @param leagueId   the UUID of the league
     * @param seasonYear the season year (e.g. 2025)
     * @return list of game summaries
     */
    List<GameDetailResponseDto> findGameSummariesByLeagueAndSeason(UUID leagueId, int seasonYear);

    /**
     * Simulates the result of a match using predefined rules or randomization.
     *
     * @param matchId the UUID of the match to simulate
     * @return the simulated match result with full details
     */
    GameDetailResponseDto simulateMatch(UUID matchId);

    /**
     * Retrieves upcoming matches for a specific team.
     *
     * @param dto the filter request containing teamId and/or leagueId
     * @return list of upcoming matches for the team
     */
    List<GameDetailResponseDto> getUpcomingMatchesForTeam(RetrieveUpcomingMatchesRequestDto dto);

    /**
     * Retrieves all upcoming matches for a given league.
     *
     * @param dto the filter request containing leagueId
     * @return list of upcoming matches for the league
     */
    List<GameDetailResponseDto> getUpcomingMatchesForLeague(RetrieveUpcomingMatchesRequestDto dto);
}