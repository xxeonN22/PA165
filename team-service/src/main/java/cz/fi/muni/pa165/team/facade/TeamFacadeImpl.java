package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.team.api.dto.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.team.api.dto.TeamDto;
import cz.fi.muni.pa165.team.api.dto.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.api.dto.TeamSimpleResponseDto;
import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.model.Team;
import cz.fi.muni.pa165.team.mappers.EuropeChampionsLeagueMapper;
import cz.fi.muni.pa165.team.mappers.TeamMapper;
import cz.fi.muni.pa165.team.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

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
    public TeamDto createTeam(TeamDto teamDto) {
        Team created = teamService.createTeam(teamMapper.toEntity(teamDto));
        return teamMapper.toDto(created);
    }

    @Override
    public TeamDto updateTeam(UUID id, TeamDto teamDto) {
        Team updated = teamService.updateTeam(id, teamMapper.toEntity(teamDto));
        return teamMapper.toDto(updated);
    }

    @Override
    public TeamDto findById(UUID id) {
        return teamMapper.toDto(teamService.findById(id));
    }

    @Override
    public List<TeamSimpleResponseDto> findAll() {
        return teamService.findAll().stream()
                .map(teamMapper::toSimpleDto)
                .toList();
    }

    @Override
    public List<TeamSimpleResponseDto> findAvailableTeams() {
        return teamService.findAvailableTeams().stream()
                .map(teamMapper::toSimpleDto)
                .toList();
    }

    @Override
    public List<TeamSimpleResponseDto> findByLeagueId(UUID leagueId) {
        return teamService.findByLeagueId(leagueId).stream()
                .map(teamMapper::toSimpleDto)
                .toList();
    }

    @Override
    public void assignManager(UUID teamId, UUID managerId) {
        teamService.assignManager(teamId, managerId);
    }

    @Override
    public void removeManager(UUID teamId) {
        teamService.removeManager(teamId);
    }

    @Override
    public void assignPlayer(UUID teamId, UUID playerId) {
        teamService.assignPlayer(teamId, playerId);
    }

    @Override
    public void removePlayer(UUID teamId, UUID playerId) {
        teamService.removePlayer(teamId, playerId);
    }

    @Override
    public void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId) {
        teamService.transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Override
    public void assignTeamToLeague(UUID teamId, UUID leagueId) {
        teamService.assignTeamToLeague(teamId, leagueId);
    }

    @Override
    public void deleteTeam(UUID teamId) {
        teamService.deleteTeam(teamId);
    }

    @Override
    public List<UUID> getPlayerIdsFromTeam(UUID teamId) {
        return teamService.getPlayerIdsFromTeam(teamId);
    }

    @Override
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId) {
        return teamService.getTeamRosterWithStats(teamId);
    }

    @Override
    public EuropeChampionsLeagueDto createLeague(EuropeChampionsLeagueDto leagueDto) {
        EuropeChampionsLeague created = teamService.createLeague(leagueMapper.toEntity(leagueDto));
        return leagueMapper.toDto(created);
    }

    @Override
    public EuropeChampionsLeagueDto updateLeague(UUID id, EuropeChampionsLeagueDto leagueDto) {
        EuropeChampionsLeague updated = teamService.updateLeague(id, leagueMapper.toEntity(leagueDto));
        return leagueMapper.toDto(updated);
    }

    @Override
    public EuropeChampionsLeagueDto findLeagueById(UUID id) {
        return leagueMapper.toDto(teamService.findLeagueById(id));
    }

    @Override
    public List<EuropeChampionsLeagueDto> findAllLeagues() {
        return teamService.findAllLeagues().stream()
                .map(leagueMapper::toDto)
                .toList();
    }

    @Override
    public void deleteLeague(UUID id) {
        teamService.deleteLeague(id);
    }
}
