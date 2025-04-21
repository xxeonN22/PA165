package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;

import java.util.List;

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
    BaseTeamDto createTeam(CreateTeamRequestDto teamDto);

    /**
     * Updates an existing team by ID.
     *
     * @param id      the ID of the team to update
     * @param teamDto the DTO containing updated team data
     * @return the updated team's details
     */
    BaseTeamDto updateTeam(Long id, UpdateTeamRequestDto teamDto);

    /**
     * Finds detailed information about a team by its ID.
     *
     * @param id the ID of the team
     * @return detailed team information, including league, manager, and players
     */
    TeamDetailResponseDto findById(Long id);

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
     * @param leagueId the ID of the league
     * @return list of teams in the league
     */
    List<TeamWithLeagueAndManagerDto> findByLeagueId(Long leagueId);

    /**
     * Assigns a manager to a specific team.
     *
     * @param teamId    the ID of the team
     * @param managerId the ID of the manager to assign
     */
    void assignManager(Long teamId, Long managerId);

    /**
     * Removes the manager assigned to a specific team.
     *
     * @param teamId the ID of the team
     */
    void removeManager(Long teamId);

    /**
     * Assigns a player to a team.
     *
     * @param teamId   the ID of the team
     * @param playerId the ID of the player to assign
     */
    void assignPlayer(Long teamId, Long playerId);

    /**
     * Removes a player from a team.
     *
     * @param teamId   the ID of the team
     * @param playerId the ID of the player to remove
     */
    void removePlayer(Long teamId, Long playerId);

    /**
     * Transfers a player from one team to another.
     *
     * @param fromTeamId the ID of the current team
     * @param toTeamId   the ID of the destination team
     * @param playerId   the ID of the player to transfer
     */
    void transferPlayer(Long fromTeamId, Long toTeamId, Long playerId);

    /**
     * Assigns a team to a specific league.
     *
     * @param teamId   the ID of the team
     * @param leagueId the ID of the league
     */
    void assignTeamToLeague(Long teamId, Long leagueId);

    /**
     * Removes a team from its current league.
     *
     * @param teamId the ID of the team
     */
    void removeTeamFromLeague(Long teamId);

    /**
     * Deletes a team by its ID.
     *
     * @param teamId the ID of the team to delete
     */
    void deleteTeam(Long teamId);

    /**
     * Retrieves the IDs of all players assigned to a specific team.
     *
     * @param teamId the ID of the team
     * @return list of player UUIDs
     */
    List<Long> getPlayerIdsFromTeam(Long teamId);

    /**
     * Retrieves detailed stats for all players in a team's roster.
     *
     * @param teamId the ID of the team
     * @return team roster with player statistics
     */
    TeamPlayersStatsResponseDto getTeamRosterWithStats(Long teamId);

    /**
     * Creates a new league based on the provided data.
     *
     * @param dto the DTO containing league information
     * @return the created league's details
     */
    LeagueWithoutTeamsDto createLeague(UpsertLeagueRequestDto dto);

    /**
     * Updates an existing league by ID.
     *
     * @param id        the ID of the league to update
     * @param leagueDto the DTO containing updated league data
     * @return the updated league's details
     */
    LeagueWithoutTeamsDto updateLeague(Long id, UpsertLeagueRequestDto leagueDto);

    /**
     * Finds a league by its ID.
     *
     * @param id the ID of the league
     * @return the league's details
     */
    EuropeChampionsLeagueDto findLeagueById(Long id);

    /**
     * Retrieves all leagues without their associated teams.
     *
     * @return list of leagues
     */
    List<LeagueWithoutTeamsDto> findAllLeagues();

    /**
     * Deletes a league by its ID.
     *
     * @param id the ID of the league to delete
     */
    void deleteLeague(Long id);

    /**
     * Retrieves simple information about a team (id, name, budget) by its ID.
     *
     * @param teamId the ID of the team
     * @return a {@link TeamSimpleResponseDto} containing the team's basic information
     */
    TeamSimpleResponseDto findSimpleById(Long teamId);

    /**
     * Retrieves simple information about multiple teams by their IDs.
     *
     * @param teamIds the list of team IDs
     * @return a list of {@link TeamSimpleResponseDto} containing basic info of each team
     */
    List<TeamSimpleResponseDto> findSimplesByIds(List<Long> teamIds);
}