package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateLeagueRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.mappers.EuropeChampionsLeagueMapper;
import cz.fi.muni.pa165.team.mappers.TeamMapper;
import cz.fi.muni.pa165.team.service.TeamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class TeamFacadeImpl implements TeamFacade {

    private final TeamService teamService;
    private final TeamMapper teamMapper;
    private final EuropeChampionsLeagueMapper leagueMapper;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public TeamFacadeImpl(TeamService teamService, TeamMapper teamMapper, EuropeChampionsLeagueMapper leagueMapper) {
        this.teamService = teamService;
        this.teamMapper = teamMapper;
        this.leagueMapper = leagueMapper;
    }

    @Override
    public TeamDto createTeam(CreateTeamRequestDto teamDto) {
        log.info("[TeamFacade] : Creating team '{}'", teamDto.getTeam().getName());
        Team created = teamService.createTeam(teamMapper.toEntity(teamDto));
        return teamMapper.toDto(created);
    }

    @Override
    public TeamDto updateTeam(UUID id, UpdateTeamRequestDto teamDto) {
        log.info("[TeamFacade] : Updating team ID '{}'", id);
        Team updated = teamService.updateTeam(id, teamMapper.toEntity(teamDto));
        return teamMapper.toDto(updated);
    }

    @Override
    public TeamDetailResponseDto findById(UUID id) {
        log.info("[TeamFacade] : Finding team by ID '{}'", id);
        return teamMapper.toTeamDetailDto(teamService.findById(id));
    }

    @Override
    public List<TeamWithLeagueAndManagerDto> findAll() {
        log.info("[TeamFacade] : Fetching all teams");
        return teamService.findAll().stream()
                .map(teamMapper::toTeamWithLeagueAndManagerDto)
                .toList();
    }

    @Override
    public List<TeamWithLeagueAndManagerDto> findAvailableTeams() {
        log.info("[TeamFacade] : Fetching available teams (without managers)");
        return teamService.findAvailableTeams().stream()
                .map(teamMapper::toTeamWithLeagueAndManagerDto)
                .toList();
    }

    @Override
    public List<TeamWithLeagueAndManagerDto> findByLeagueId(UUID leagueId) {
        log.info("[TeamFacade] : Finding teams in league '{}'", leagueId);
        return teamService.findByLeagueId(leagueId).stream()
                .map(teamMapper::toTeamWithLeagueAndManagerDto)
                .toList();
    }

    @Override
    public void assignManager(UUID teamId, UUID managerId) {
        log.info("[TeamFacade] : Assigning manager '{}' to team '{}'", managerId, teamId);
        teamService.assignManager(teamId, managerId);
    }

    @Override
    public void removeManager(UUID teamId) {
        log.info("[TeamFacade] : Removing manager from team '{}'", teamId);
        teamService.removeManager(teamId);
    }

    @Override
    public void assignPlayer(UUID teamId, UUID playerId) {
        log.info("[TeamFacade] : Assigning player '{}' to team '{}'", playerId, teamId);
        teamService.assignPlayer(teamId, playerId);
    }

    @Override
    public void removePlayer(UUID teamId, UUID playerId) {
        log.info("[TeamFacade] : Removing player '{}' from team '{}'", playerId, teamId);
        teamService.removePlayer(teamId, playerId);
    }

    @Override
    public void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId) {
        log.info("[TeamFacade] : Transferring player '{}' from team '{}' to team '{}'", playerId, fromTeamId, toTeamId);
        teamService.transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Override
    public void assignTeamToLeague(UUID teamId, UUID leagueId) {
        log.info("[TeamFacade] : Assigning team '{}' to league '{}'", teamId, leagueId);
        teamService.assignTeamToLeague(teamId, leagueId);
    }

    @Override
    public void removeTeamFromLeague(UUID teamId) {
        log.info("[TeamFacade] : Removing team {} from league", teamId);
        teamService.removeTeamFromLeague(teamId);
    }

    @Override
    public void deleteTeam(UUID teamId) {
        log.info("[TeamFacade] : Deleting team '{}'", teamId);
        teamService.deleteTeam(teamId);
    }

    @Override
    public List<UUID> getPlayerIdsFromTeam(UUID teamId) {
        log.info("[TeamFacade] : Getting player IDs from team '{}'", teamId);
        return teamService.getPlayerIdsFromTeam(teamId);
    }

    @Override
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId) {
        log.info("[TeamFacade] : Getting roster with stats for team '{}'", teamId);
        return teamService.getTeamRosterWithStats(teamId);
    }

    @Override
    public EuropeChampionsLeagueDto createLeague(LeagueWithoutTeamsDto leagueDto) {
        log.info("[TeamFacade] : Creating league '{}'", leagueDto.getName());
        EuropeChampionsLeague created = teamService.createLeague(leagueMapper.toEntity(leagueDto));
        return leagueMapper.toDto(created);
    }

    @Override
    public EuropeChampionsLeagueDto updateLeague(UUID id, UpdateLeagueRequestDto leagueDto) {
        log.info("[TeamFacade] : Updating league ID '{}'", id);
        EuropeChampionsLeague updated = teamService.updateLeague(id, leagueMapper.toEntity(leagueDto));
        return leagueMapper.toDto(updated);
    }

    @Override
    public EuropeChampionsLeagueDto findLeagueById(UUID id) {
        log.info("[TeamFacade] : Finding league by ID '{}'", id);
        return leagueMapper.toDto(teamService.findLeagueById(id));
    }

    @Override
    public List<LeagueWithoutTeamsDto> findAllLeagues() {
        log.info("[TeamFacade] : Fetching all leagues");
        return teamService.findAllLeagues().stream()
                .map(leagueMapper::toShortDto)
                .toList();
    }

    @Override
    public void deleteLeague(UUID id) {
        log.info("[TeamFacade] : Deleting league '{}'", id);
        teamService.deleteLeague(id);
    }
}