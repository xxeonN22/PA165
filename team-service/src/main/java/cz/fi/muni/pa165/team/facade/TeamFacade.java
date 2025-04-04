package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateLeagueRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;

import java.util.List;
import java.util.UUID;

/**
 * Facade interface for managing teams, leagues, and managers.
 * Provides high-level operations for handling team assignments, transfers, and league management.
 */
public interface TeamFacade {

    /**
     * Creates a new team based on the given request DTO.
     *
     * @param teamDto the request DTO containing team creation data
     * @return the created team's details
     */
    TeamDto createTeam(CreateTeamRequestDto teamDto);

    /**
     * Updates an existing team by ID.
     *
     * @param id      the UUID of the team to update
     * @param teamDto the DTO containing updated team data
     * @return the updated team's details
     */
    TeamDto updateTeam(UUID id, UpdateTeamRequestDto teamDto);

    /**
     * Finds detailed information about a team by its ID.
     *
     * @param id the UUID of the team
     * @return detailed team information, including league, manager, and players
     */
    TeamDetailResponseDto findById(UUID id);

    /**
     * Retrieves a list of all teams with their associated league and manager.
     *
     * @return list of teams
     */
    List<TeamWithLeagueAndManagerDto> findAll();

    /**
     * Finds all teams that do not have a manager assigned.
     *
     * @return list of teams without managers
     */
    List<TeamWithLeagueAndManagerDto> findAvailableTeams();

    /**
     * Finds all teams assigned to a specific league.
     *
     * @param leagueId the UUID of the league
     * @return list of teams in the league
     */
    List<TeamWithLeagueAndManagerDto> findByLeagueId(UUID leagueId);

    /**
     * Assigns a manager to a specific team.
     *
     * @param teamId    the UUID of the team
     * @param managerId the UUID of the manager to assign
     */
    void assignManager(UUID teamId, UUID managerId);

    /**
     * Removes the manager assigned to a specific team.
     *
     * @param teamId the UUID of the team
     */
    void removeManager(UUID teamId);

    /**
     * Assigns a player to a team.
     *
     * @param teamId   the UUID of the team
     * @param playerId the UUID of the player to assign
     */
    void assignPlayer(UUID teamId, UUID playerId);

    /**
     * Removes a player from a team.
     *
     * @param teamId   the UUID of the team
     * @param playerId the UUID of the player to remove
     */
    void removePlayer(UUID teamId, UUID playerId);

    /**
     * Transfers a player from one team to another.
     *
     * @param fromTeamId the UUID of the current team
     * @param toTeamId   the UUID of the destination team
     * @param playerId   the UUID of the player to transfer
     */
    void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId);

    /**
     * Assigns a team to a specific league.
     *
     * @param teamId   the UUID of the team
     * @param leagueId the UUID of the league
     */
    void assignTeamToLeague(UUID teamId, UUID leagueId);

    /**
     * Removes a team from its current league.
     *
     * @param teamId the UUID of the team
     */
    void removeTeamFromLeague(UUID teamId);

    /**
     * Deletes a team by its ID.
     *
     * @param teamId the UUID of the team to delete
     */
    void deleteTeam(UUID teamId);

    /**
     * Retrieves the IDs of all players assigned to a specific team.
     *
     * @param teamId the UUID of the team
     * @return list of player UUIDs
     */
    List<UUID> getPlayerIdsFromTeam(UUID teamId);

    /**
     * Retrieves detailed stats for all players in a team's roster.
     *
     * @param teamId the UUID of the team
     * @return team roster with player statistics
     */
    TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId);

    /**
     * Creates a new league based on the provided data.
     *
     * @param leagueDto the DTO containing league information
     * @return the created league's details
     */
    EuropeChampionsLeagueDto createLeague(LeagueWithoutTeamsDto leagueDto);

    /**
     * Updates an existing league by ID.
     *
     * @param id        the UUID of the league to update
     * @param leagueDto the DTO containing updated league data
     * @return the updated league's details
     */
    EuropeChampionsLeagueDto updateLeague(UUID id, UpdateLeagueRequestDto leagueDto);

    /**
     * Finds a league by its ID.
     *
     * @param id the UUID of the league
     * @return the league's details
     */
    EuropeChampionsLeagueDto findLeagueById(UUID id);

    /**
     * Retrieves all leagues without their associated teams.
     *
     * @return list of leagues
     */
    List<LeagueWithoutTeamsDto> findAllLeagues();

    /**
     * Deletes a league by its ID.
     *
     * @param id the UUID of the league to delete
     */
    void deleteLeague(UUID id);
}
