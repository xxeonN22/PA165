package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Team;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for handling core logic related to teams, players, managers, and leagues.
 */
public interface TeamService {

    /**
     * Creates a new team.
     *
     * @param team the team entity to create
     * @return the created team
     */
    Team createTeam(Team team);

    /**
     * Updates an existing team by ID.
     *
     * @param id          the ID of the team to update
     * @param updatedTeam the updated team entity
     * @return the updated team
     */
    Team updateTeam(UUID id, Team updatedTeam);

    /**
     * Finds a team by its ID.
     *
     * @param id the ID of the team
     * @return the found team
     */
    Team findById(UUID id);

    /**
     * Retrieves all teams.
     *
     * @return list of all teams
     */
    List<Team> findAll();

    /**
     * Finds all teams without a manager assigned.
     *
     * @return list of available teams
     */
    List<Team> findAvailableTeams();

    /**
     * Retrieves all teams in a given league.
     *
     * @param leagueId the ID of the league
     * @return list of teams in the league
     */
    List<Team> findByLeagueId(UUID leagueId);

    /**
     * Deletes a team by ID.
     *
     * @param id the ID of the team to delete
     */
    void deleteTeam(UUID id);

    /**
     * Assigns a manager to a team.
     *
     * @param teamId    the ID of the team
     * @param managerId the ID of the manager to assign
     */
    void assignManager(UUID teamId, UUID managerId);

    /**
     * Removes the manager from a team.
     *
     * @param teamId the ID of the team
     */
    void removeManager(UUID teamId);

    /**
     * Assigns a player to a team.
     *
     * @param teamId   the ID of the team
     * @param playerId the ID of the player to assign
     */
    void assignPlayer(UUID teamId, UUID playerId);

    /**
     * Removes a player from a team.
     *
     * @param teamId   the ID of the team
     * @param playerId the ID of the player to remove
     */
    void removePlayer(UUID teamId, UUID playerId);

    /**
     * Transfers a player from one team to another.
     *
     * @param fromTeamId the ID of the team the player is leaving
     * @param toTeamId   the ID of the team the player is joining
     * @param playerId   the ID of the player to transfer
     */
    void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId);

    /**
     * Retrieves the IDs of all players assigned to a team.
     *
     * @param teamId the ID of the team
     * @return list of player UUIDs
     */
    List<UUID> getPlayerIdsFromTeam(UUID teamId);

    /**
     * Retrieves team roster along with player statistics.
     *
     * @param teamId the ID of the team
     * @return team roster with statistics
     */
    TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId);

    /**
     * Assigns a team to a league.
     *
     * @param teamId   the ID of the team
     * @param leagueId the ID of the league
     */
    void assignTeamToLeague(UUID teamId, UUID leagueId);

    /**
     * Removes a team from its current league.
     *
     * @param teamId the ID of the team
     */
    void removeTeamFromLeague(UUID teamId);

    /**
     * Creates a new league.
     *
     * @param league the league entity to create
     * @return the created league
     */
    EuropeChampionsLeague createLeague(EuropeChampionsLeague league);

    /**
     * Updates an existing league.
     *
     * @param id            the ID of the league to update
     * @param updatedLeague the updated league entity
     * @return the updated league
     */
    EuropeChampionsLeague updateLeague(UUID id, EuropeChampionsLeague updatedLeague);

    /**
     * Deletes a league by its ID.
     *
     * @param id the ID of the league to delete
     */
    void deleteLeague(UUID id);

    /**
     * Finds a league by its ID.
     *
     * @param id the ID of the league
     * @return the found league
     */
    EuropeChampionsLeague findLeagueById(UUID id);

    /**
     * Retrieves all leagues.
     *
     * @return list of all leagues
     */
    List<EuropeChampionsLeague> findAllLeagues();
}