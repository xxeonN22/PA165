package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;

import java.util.List;
import java.util.UUID;

public interface TeamFacade {
    TeamDto createTeam(TeamDto teamDto);

    TeamDto updateTeam(UUID id, TeamDto teamDto);

    TeamDto findById(UUID id);

    List<TeamSimpleResponseDto> findAll();

    List<TeamSimpleResponseDto> findAvailableTeams();

    List<TeamSimpleResponseDto> findByLeagueId(UUID leagueId);

    void assignManager(UUID teamId, UUID managerId);

    void removeManager(UUID teamId);

    void assignPlayer(UUID teamId, UUID playerId);

    void removePlayer(UUID teamId, UUID playerId);

    void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId);

    void assignTeamToLeague(UUID teamId, UUID leagueId);

    void deleteTeam(UUID teamId);

    List<UUID> getPlayerIdsFromTeam(UUID teamId);

    TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId);

    EuropeChampionsLeagueDto createLeague(EuropeChampionsLeagueDto leagueDto);

    EuropeChampionsLeagueDto updateLeague(UUID id, EuropeChampionsLeagueDto leagueDto);

    EuropeChampionsLeagueDto findLeagueById(UUID id);

    List<EuropeChampionsLeagueDto> findAllLeagues();

    void deleteLeague(UUID id);
}
