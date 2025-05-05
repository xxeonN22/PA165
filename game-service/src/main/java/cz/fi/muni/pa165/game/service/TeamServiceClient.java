package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.TeamDetailResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamWithLeagueAndManagerDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Feign client for communication with the Team Service.
 * Provides methods to retrieve teams by league, team roster stats, and league information.
 */
@FeignClient(name = "team-service", url = "${team.service.url}")
public interface TeamServiceClient {

    /**
     * Retrieves all teams assigned to a specific league.
     *
     * @param leagueId the ID of the league
     * @return an {@link ApiResponseDto} containing a list of teams with league and manager details
     */
    @GetMapping("/teams/league/{leagueId}")
    ApiResponseDto<List<TeamWithLeagueAndManagerDto>> getTeamsByLeague(@PathVariable("leagueId") Long leagueId);

    /**
     * Retrieves the team roster with detailed player statistics for a given team.
     *
     * @param teamId the ID of the team
     * @return an {@link ApiResponseDto} containing team player stats
     */
    @GetMapping("/teams/{teamId}/players/stats")
    ApiResponseDto<TeamPlayersStatsResponseDto> getTeamRosterWithStats(@PathVariable("teamId") Long teamId);

    /**
     * Retrieves detailed information about a league by its ID.
     *
     * @param leagueId the ID of the league
     * @return an {@link ApiResponseDto} containing league details
     */
    @GetMapping("/leagues/{leagueId}")
    ApiResponseDto<EuropeChampionsLeagueDto> getLeagueById(@PathVariable("leagueId") Long leagueId);

    /**
     * Retrieves a team by its ID.
     *
     * @param teamId the ID of the team
     * @return an {@link ApiResponseDto} containing team details
     */
    @GetMapping("/teams/{teamId}")
    ApiResponseDto<TeamDetailResponseDto> getTeamById(@PathVariable("teamId") Long teamId);
}