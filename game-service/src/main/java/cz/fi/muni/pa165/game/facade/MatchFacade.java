package cz.fi.muni.pa165.game.facade;

import cz.fi.muni.pa165.api.gameService.*;

import java.util.List;
import java.util.UUID;

public interface MatchFacade {

    /**
     * Schedules a match between two teams.
     *
     * @param request the request containing the details of the match to be scheduled
     * @return the scheduled match
     */
    MatchDto scheduleMatch(ScheduleMatchRequestDto request);

    /**
     * Retrieves the match details.
     *
     * @param matchId the ID of the match
     * @return the match details along with the match result if available
     */
    MatchWithResultDto getMatchDetails(UUID matchId);

    /**
     * Retrieves the match history for a team.
     *
     * @param teamId the ID of the team
     * @return the match history for the team
     */
    List<MatchWithResultDto> getMatchHistoryForTeam(UUID teamId);

    /**
     * Retrieves the upcoming matches for a team.
     *
     * @param teamId the ID of the team
     * @return the upcoming matches for the team
     */
    List<MatchDto> getUpcomingMatchesForTeam(UUID teamId);

    /**
     * Retrieves all matches for a specific league.
     *
     * @param leagueId the ID of the league
     * @return the list of matches for the league
     */
    List<MatchDto> getMatchesForLeague(UUID leagueId);

    /**
     * Generates a match schedule for a league for a given year.
     *
     * @param request the request containing the league ID and season year
     * @return the list of scheduled matches
     */
    List<MatchDto> generateMatchSchedule(GenerateMatchScheduleRequestDto request);

    /**
     * Simulates a match between two teams.
     *
     * @param request the request containing the IDs of the teams
     * @return the result of the simulated match
     */
    MatchResultDto simulateMatch(MatchSimulationRequestDto request);
}
