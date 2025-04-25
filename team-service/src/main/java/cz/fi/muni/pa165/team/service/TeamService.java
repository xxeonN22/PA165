package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;

import java.util.List;

/**
 * Service interface for handling core logic related to teams, players, managers, and leagues.
 */
public interface TeamService {

    /**
     * Creates a new team.
     *
     * @param team the team entity to create
     * @param leagueId the id of the league team should be part of
     * @return the created team
     */
    Team createTeam(Team team, Long leagueId);

    /**
     * Updates an existing team by ID.
     *
     * @param id          the ID of the team to update
     * @return the updated team
     */
    Team updateTeam(Long id, UpdateTeamRequestDto dto);


    /**
     * Updates the budget of a team.
     *
     * @param teamId the ID of the team
     * @param budgetId the ID of the budget to assign
     * @return the updated team
     */
    Team assignBudget(Long teamId, Long budgetId);

    /**
     * Finds a team by its ID.
     *
     * @param id the ID of the team
     * @return the found team
     */
    Team findById(Long id);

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
    List<Team> findByLeagueId(Long leagueId);

    /**
     * Deletes a team by ID.
     *
     * @param id the ID of the team to delete
     */
    void deleteTeam(Long id);

    /**
     * Assigns a manager to a team.
     *
     * @param teamId    the ID of the team
     * @param managerId the ID of the manager to assign
     */
    void assignManager(Long teamId, Long managerId);

    /**
     * Removes the manager from a team.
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
     * @param fromTeamId the ID of the team the player is leaving
     * @param toTeamId   the ID of the team the player is joining
     * @param playerId   the ID of the player to transfer
     */
    void transferPlayer(Long fromTeamId, Long toTeamId, Long playerId);

    /**
     * Retrieves the IDs of all players assigned to a team.
     *
     * @param teamId the ID of the team
     * @return list of player UUIDs
     */
    List<Long> getPlayerIdsFromTeam(Long teamId);

    /**
     * Retrieves team roster along with player statistics.
     *
     * @param teamId the ID of the team
     * @return team roster with statistics
     */
    TeamPlayersStatsResponseDto getTeamRosterWithStats(Long teamId);

    /**
     * Assigns a team to a league.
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
    EuropeChampionsLeague updateLeague(Long id, EuropeChampionsLeague updatedLeague);

    /**
     * Deletes a league by its ID.
     *
     * @param id the ID of the league to delete
     */
    void deleteLeague(Long id);

    /**
     * Finds a league by its ID.
     *
     * @param id the ID of the league
     * @return the found league
     */
    EuropeChampionsLeague findLeagueById(Long id);

    /**
     * Retrieves all leagues.
     *
     * @return list of all leagues
     */
    List<EuropeChampionsLeague> findAllLeagues();

    /**
     * Retrieves multiple teams by their IDs.
     *
     * @param ids the list of team IDs
     * @return the list of teams
     */
    List<Team> findByIds(List<Long> ids);
}