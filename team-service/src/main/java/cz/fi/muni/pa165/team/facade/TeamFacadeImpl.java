package cz.fi.muni.pa165.team.facade;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.data.messaging.TeamBudgetMessageDto;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;
import cz.fi.muni.pa165.team.mappers.EuropeChampionsLeagueMapper;
import cz.fi.muni.pa165.team.mappers.ManagerMapper;
import cz.fi.muni.pa165.team.mappers.PlayerMapper;
import cz.fi.muni.pa165.team.mappers.TeamMapper;
import cz.fi.muni.pa165.team.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TeamFacadeImpl implements TeamFacade {

    private final TeamService teamService;
    private final FinanceServiceClient financeService;
    private final UserServiceClient userService;
    private final PlayerServiceClient playerService;
    private final TeamMapper teamMapper;
    private final EuropeChampionsLeagueMapper leagueMapper;
    private final ManagerMapper managerMapper;
    private final PlayerMapper playerMapper;
    private final TeamBudgetMessageProducer teamBudgetMessageProducer;

    public TeamFacadeImpl(TeamService teamService, FinanceServiceClient financeService, UserServiceClient userService,
                          PlayerServiceClient playerService, TeamMapper teamMapper,
                          EuropeChampionsLeagueMapper leagueMapper, ManagerMapper managerMapper, PlayerMapper playerMapper,
                          TeamBudgetMessageProducer teamBudgetMessageProducer) {
        this.teamService = teamService;
        this.financeService = financeService;
        this.userService = userService;
        this.playerService = playerService;
        this.teamMapper = teamMapper;
        this.leagueMapper = leagueMapper;
        this.managerMapper = managerMapper;
        this.playerMapper = playerMapper;
        this.teamBudgetMessageProducer = teamBudgetMessageProducer;
    }

    @Override
    public BaseTeamDto createTeam(CreateTeamRequestDto teamDto) {
        log.info("[TeamFacade] : Creating team '{}'", teamDto.getName());

        Team team = Team.builder()
                .name(teamDto.getName())
                .build();

        Team created = teamService.createTeam(team, teamDto.getLeagueId());

        TeamBudgetMessageDto budgetMessage = new TeamBudgetMessageDto(created.getId(), teamDto.getInitialBudgetAmount());

        teamBudgetMessageProducer.sendTeamBudgetMessage(budgetMessage);
        log.info("[TeamService] : Budget creation message sent for team '{}'", created.getName());
        return teamMapper.toBaseTeamDto(created);
    }

    @Override
    public BaseTeamDto updateTeam(Long id, UpdateTeamRequestDto dto) {
        log.info("[TeamFacade] : Updating team ID '{}'", id);
        Team updated = teamService.updateTeam(id, dto);

        BaseTeamDto baseTeamDto = teamMapper.toBaseTeamDto(updated);
        ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(id);
        baseTeamDto.setBudget(budgetResponse.getData().getAmount());

        return baseTeamDto;
    }

    @Override
    public TeamDetailResponseDto findById(Long id) {
        log.info("[TeamFacade] : Finding team by ID '{}'", id);

        Team team = teamService.findById(id);
        TeamDetailResponseDto dto = teamMapper.toTeamDetailDto(team);

        if (team.getManagerId() != null) {
            dto.setManager(managerMapper.toShortDto(
                    userService.getUserById(team.getManagerId()).getData()
            ));
        }

        dto.setPlayers(
                Optional.ofNullable(playerService.getPlayersByTeamId(team.getId()))
                        .map(ApiResponseDto::getData)
                        .orElse(Collections.emptyList())
                        .stream()
                        .map(playerMapper::toShortDto)
                        .collect(Collectors.toList())
        );

        dto.setBudget(
                Optional.ofNullable(financeService.getByTeamId(team.getId()))
                        .map(ApiResponseDto::getData)
                        .map(BudgetResponseDto::getAmount)
                        .orElse(null)
        );

        return dto;
    }

    @Override
    public TeamSimpleResponseDto findSimpleById(Long teamId) {
        log.info("[TeamFacade] - Retrieving simple team info for ID: {}", teamId);
        Team team = teamService.findById(teamId);
        TeamSimpleResponseDto dto = teamMapper.toSimpleDto(team);

        ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(teamId);
        dto.setBudget(budgetResponse.getData().getAmount());

        return dto;
    }

    @Override
    public List<TeamSimpleResponseDto> findSimplesByIds(List<Long> teamIds) {
        log.info("[TeamFacade] Finding simple teams for IDs: {}", teamIds);
        List<Team> teams = teamService.findByIds(teamIds);

        return teams.stream()
                .map(team -> {
                    TeamSimpleResponseDto dto = teamMapper.toSimpleDto(team);
                    ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(team.getId());
                    dto.setBudget(budgetResponse.getData().getAmount());
                    return dto;
                })
                .toList();
    }

    @Override
    public List<TeamWithLeagueAndManagerDto> findAll() {
        log.info("[TeamFacade] : Fetching all teams");
        List<Team> teams = teamService.findAll();

        return teams.stream()
                .map(team -> {
                    TeamWithLeagueAndManagerDto dto = teamMapper.toTeamWithLeagueAndManagerDto(team);

                    if (team.getManagerId() != null) {
                        ApiResponseDto<ManagerResponseDto> response = userService.getUserById(team.getManagerId());
                        ManagerResponseDto userDto = response.getData();

                        dto.setManager(managerMapper.toShortDto(userDto));
                    }

                    ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(team.getId());
                    dto.getTeam().setBudget(budgetResponse.getData().getAmount());

                    return dto;
                }).toList();
    }

    @Override
    public List<TeamWithLeagueAndManagerDto> findAvailableTeams() {
        log.info("[TeamFacade] : Fetching available teams (without managers)");

        return teamService.findAvailableTeams().stream()
                .map(team -> {
                    TeamWithLeagueAndManagerDto dto = teamMapper.toTeamWithLeagueAndManagerDto(team);

                    ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(team.getId());
                    dto.getTeam().setBudget(budgetResponse.getData().getAmount());

                    return dto;
                }).toList();
    }

    @Override
    public List<TeamWithLeagueAndManagerDto> findByLeagueId(Long leagueId) {
        log.info("[TeamFacade] : Finding teams in league '{}'", leagueId);
        return teamService.findByLeagueId(leagueId).stream()
                .map(team -> {
                    TeamWithLeagueAndManagerDto dto = teamMapper.toTeamWithLeagueAndManagerDto(team);

                    Long managerId = team.getManagerId();
                    if (managerId != null) {
                        ManagerResponseDto manager = userService.getUserById(managerId).getData();
                        dto.setManager(managerMapper.toShortDto(manager));
                    } else {
                        dto.setManager(null);
                    }

                    ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(team.getId());
                    dto.getTeam().setBudget(budgetResponse.getData().getAmount());

                    return dto;
                }).toList();
    }

    @Override
    public void assignManager(Long teamId, Long managerId) {
        log.info("[TeamFacade] : Assigning manager '{}' to team '{}'", managerId, teamId);
        teamService.assignManager(teamId, managerId);
    }

    @Override
    public void removeManager(Long teamId) {
        log.info("[TeamFacade] : Removing manager from team '{}'", teamId);
        teamService.removeManager(teamId);
    }

    @Override
    public void assignPlayer(Long teamId, Long playerId) {
        log.info("[TeamFacade] : Assigning player '{}' to team '{}'", playerId, teamId);
        teamService.assignPlayer(teamId, playerId);
    }

    @Override
    public void removePlayer(Long teamId, Long playerId) {
        log.info("[TeamFacade] : Removing player '{}' from team '{}'", playerId, teamId);
        teamService.removePlayer(teamId, playerId);
    }

    @Override
    public void transferPlayer(Long fromTeamId, Long toTeamId, Long playerId) {
        log.info("[TeamFacade] : Transferring player '{}' from team '{}' to team '{}'", playerId, fromTeamId, toTeamId);
        teamService.transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Override
    public void assignTeamToLeague(Long teamId, Long leagueId) {
        log.info("[TeamFacade] : Assigning team '{}' to league '{}'", teamId, leagueId);
        teamService.assignTeamToLeague(teamId, leagueId);
    }

    @Override
    public void removeTeamFromLeague(Long teamId) {
        log.info("[TeamFacade] : Removing team {} from league", teamId);
        teamService.removeTeamFromLeague(teamId);
    }

    @Override
    public void deleteTeam(Long teamId) {
        log.info("[TeamFacade] : Deleting team '{}'", teamId);
        teamService.deleteTeam(teamId);
    }

    @Override
    public List<Long> getPlayerIdsFromTeam(Long teamId) {
        log.info("[TeamFacade] : Getting player IDs from team '{}'", teamId);
        return teamService.getPlayerIdsFromTeam(teamId);
    }

    @Override
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(Long teamId) {
        log.info("[TeamFacade] : Getting roster with stats for team '{}'", teamId);
        return teamService.getTeamRosterWithStats(teamId);
    }

    @Override
    public LeagueWithoutTeamsDto createLeague(UpsertLeagueRequestDto dto) {
        EuropeChampionsLeague league = leagueMapper.toEntity(dto);
        EuropeChampionsLeague created = teamService.createLeague(league);
        return leagueMapper.toShortDto(created);
    }

    @Override
    public LeagueWithoutTeamsDto updateLeague(Long id, UpsertLeagueRequestDto leagueDto) {
        EuropeChampionsLeague updated = teamService.updateLeague(id, leagueMapper.toEntity(leagueDto));
        return leagueMapper.toShortDto(updated);
    }

    @Override
    public EuropeChampionsLeagueDto findLeagueById(Long id) {
        log.info("[TeamFacade] : Finding league by ID '{}'", id);

        EuropeChampionsLeagueDto leagueDto = leagueMapper.toDto(teamService.findLeagueById(id));

        if (leagueDto.getTeams() != null) {
            for (TeamSimpleResponseDto team : leagueDto.getTeams()) {
                ApiResponseDto<BudgetResponseDto> budgetResponse = financeService.getByTeamId(team.getId());
                team.setBudget(budgetResponse.getData().getAmount());
            }
        }

        return leagueDto;
    }

    @Override
    public List<LeagueWithoutTeamsDto> findAllLeagues() {
        log.info("[TeamFacade] : Fetching all leagues");
        return teamService.findAllLeagues().stream()
                .map(leagueMapper::toShortDto)
                .toList();
    }

    @Override
    public void deleteLeague(Long id) {
        log.info("[TeamFacade] : Deleting league '{}'", id);
        teamService.deleteLeague(id);
    }
}