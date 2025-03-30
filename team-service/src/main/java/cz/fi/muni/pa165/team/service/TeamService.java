package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.team.api.dto.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.model.Team;

import java.util.List;
import java.util.UUID;

public interface TeamService {

    Team createTeam(Team team);

    Team updateTeam(UUID id, Team updatedTeam);

    Team findById(UUID id);

    Team findByManagerId(UUID managerId);

    List<Team> findAll();

    List<Team> findAvailableTeams();

    List<Team> findByLeagueId(UUID leagueId);

    void assignManager(UUID teamId, UUID managerId);

    void removeManager(UUID teamId);

    void assignPlayer(UUID teamId, UUID playerId);

    void removePlayer(UUID teamId, UUID playerId);

    void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId);

    void assignTeamToLeague(UUID teamId, UUID leagueId);

    void deleteTeam(UUID id);

    List<UUID> getPlayerIdsFromTeam(UUID teamId);

    TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId);

    EuropeChampionsLeague createLeague(EuropeChampionsLeague league);

    EuropeChampionsLeague updateLeague(UUID id, EuropeChampionsLeague updatedLeague);

    void deleteLeague(UUID id);

    EuropeChampionsLeague findLeagueById(UUID id);

    List<EuropeChampionsLeague> findAllLeagues();
}