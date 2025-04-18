package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.data.model.Manager;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.team.api.dto.AssignPlayerTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.mappers.ManagerMapper;
import cz.fi.muni.pa165.team.mappers.PlayerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final EuropeChampionsLeagueRepository leagueRepository;
    private final PlayerServiceClient playerService;
    private final UserServiceClient userService;
    private final FinanceServiceClient financeService;
    private final ManagerMapper managerMapper;
    private final PlayerMapper playerMapper;

    @Autowired
    public TeamServiceImpl(TeamRepository teamRepository,
                           EuropeChampionsLeagueRepository leagueRepository,
                           PlayerServiceClient playerService, UserServiceClient userService, FinanceServiceClient financeService, ManagerMapper managerMapper, PlayerMapper playerMapper) {
        this.teamRepository = teamRepository;
        this.leagueRepository = leagueRepository;
        this.playerService = playerService;
        this.userService = userService;
        this.financeService = financeService;
        this.managerMapper = managerMapper;
        this.playerMapper = playerMapper;
    }

    @Override
    @Transactional
    public Team createTeam(Team team, Long leagueId, BigDecimal initialBudgetAmount) {
        log.info("[TeamService] : Creating team {}", team.getName());

        if (leagueId != null) {
            EuropeChampionsLeague league = leagueRepository.findById(leagueId)
                    .orElseThrow(() -> new ResourceNotFoundException("League with ID " + leagueId + " not found"));
            team.setLeague(league);
        }

        boolean nameExistsInLeague = teamRepository.findAll().stream()
                .filter(existing -> existing.getLeague() != null)
                .filter(existing -> existing.getDeletedAt() == null)
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(team.getName()) &&
                        existing.getLeague().getId().equals(leagueId));

        if (nameExistsInLeague) {
            log.warn("[TeamService] : Team with name '{}' already exists in the league", team.getName());
            throw new ConflictException("Team with name '" + team.getName() + "' already exists in this league.");
        }

        team.setBudgetId(-1L);
        Team saved = teamRepository.save(team);
        log.info("[TeamService] : Team '{}' temporarily saved with ID = {}", saved.getName(), saved.getId());

        BudgetRequestDto budgetRequest = BudgetRequestDto.builder()
                .teamId(saved.getId())
                .amount(initialBudgetAmount)
                .build();

        ApiResponseDto<BudgetResponseDto> response = financeService.create(budgetRequest);
        Long budgetId = response.getData().getBudgetId();

        saved.setBudgetId(budgetId);
        Team updated = teamRepository.save(saved);

        log.info("[TeamService] : Final team saved with budgetId {}", budgetId);
        return updated;
    }

    @Override
    @Transactional
    public Team updateTeam(Long id, UpdateTeamRequestDto dto) {
        log.info("[TeamService] : Updating team with ID {}", id);
        Team existing = findById(id);
        Long leagueId = existing.getLeague() != null ? existing.getLeague().getId() : null;

        boolean nameConflictInLeague = teamRepository.findAll().stream()
                .filter(other -> !other.getId().equals(id))
                .filter(other -> other.getLeague() != null && leagueId != null)
                .anyMatch(other ->
                        other.getName().equalsIgnoreCase(dto.getName()) &&
                                other.getLeague().getId().equals(leagueId)
                );

        if (nameConflictInLeague) {
            log.warn("[TeamService] : Name conflict detected for team '{}'", dto.getName());
            throw new ConflictException("Another team with name '" + dto.getName() + "' already exists in this league.");
        }

        existing.setName(dto.getName());

        if (dto.getBudget() != null) {
            Long budgetId = existing.getBudgetId();
            UpdateBudgetRequestDto updateBudgetDto = UpdateBudgetRequestDto.builder()
                    .amount(dto.getBudget())
                    .build();

            financeService.update(budgetId, updateBudgetDto);
            log.info("[TeamService] : Budget updated via finance-service for team '{}'", dto.getName());
        }

        teamRepository.save(existing);
        log.info("[TeamService] : Team '{}' updated successfully", dto.getName());
        return existing;
    }

    @Override
    @Transactional(readOnly = true)
    public Team findById(Long id) {
        log.info("[TeamService] : Finding team by ID {}", id);
        return teamRepository.findById(id)
                .filter(team -> team.getDeletedAt() == null)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Team with ID {} not found", id);
                    return new ResourceNotFoundException("Team with ID " + id + " not found.");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> findAll() {
        log.info("[TeamService] : Fetching all active teams");
        return teamRepository.findAll().stream()
                .filter(team -> team.getDeletedAt() == null)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> findAvailableTeams() {
        log.info("[TeamService] : Fetching available teams without managers");
        return teamRepository.findAll().stream()
                .filter(team -> team.getDeletedAt() == null)
                .filter(team -> team.getManagerId() == null)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> findByLeagueId(Long leagueId) {
        log.info("[TeamService] : Finding active teams by league ID {}", leagueId);
        return teamRepository.findAll().stream()
                .filter(team -> team.getDeletedAt() == null)
                .filter(team -> team.getLeague() != null && team.getLeague().getId().equals(leagueId))
                .toList();
    }

    @Override
    @Transactional
    public void assignManager(Long teamId, Long managerId) {
        log.info("[TeamService] : Assigning manager {} to team {}", managerId, teamId);

        Team team = findById(teamId);

        if (team.getManagerId() != null) {
            log.warn("[TeamService] : Team already has a manager");
            throw new ConflictException("Team already has a manager.");
        }

        UserResponseDto userDto = userService.getUserById(managerId).getData();

        if (!"MANAGER".equalsIgnoreCase(String.valueOf(userDto.getRole()))) {
            log.warn("[TeamService] : User with ID {} is not a manager", managerId);
            throw new ConflictException("User is not a manager.");
        }

        Manager manager = managerMapper.toEntity(userDto);

        if (manager.getTeamId() != null) {
            log.warn("[TeamService] : Manager is already assigned to another team");
            throw new ConflictException("Manager is already assigned to another team");
        }

        team.setManagerId(managerId);

        teamRepository.save(team);

        log.info("[TeamService] : Manager {} assigned to team {}", managerId, teamId);
    }

    @Override
    @Transactional
    public void removeManager(Long teamId) {
        log.info("[TeamService] : Removing manager from team {}", teamId);

        Team team = findById(teamId);

        if (team.getManagerId() != null) {
            team.setManagerId(null);
        }

        teamRepository.save(team);
        log.info("[TeamService] : Manager removed from team {}", teamId);
    }

    @Override
    @Transactional
    public void assignPlayer(Long teamId, Long playerId) {
        log.info("[TeamService] : Assigning player {} to team {}", playerId, teamId);

        findById(teamId);

        PlayerResponseDto player = playerService.getPlayerById(playerId).getData();

        Long currentTeamId = player.getTeam() != null ? player.getTeam().getId() : null;

        if (Objects.equals(currentTeamId, teamId)) {
            log.warn("[TeamService] : Player {} already assigned to this team", playerId);
            throw new ConflictException("Player is already assigned to this team.");
        }

        AssignPlayerTeamRequestDto dto = playerMapper.toRequestDto(player);
        dto.setTeamId(teamId);

        playerService.updatePlayer(playerId, dto);

        log.info("[TeamService] : Player {} assigned to team {}", playerId, teamId);
    }

    @Override
    @Transactional
    public void removePlayer(Long teamId, Long playerId) {
        log.info("[TeamService] : Removing player {} from team {}", playerId, teamId);

        findById(teamId);

        PlayerResponseDto playerDto = playerService.getPlayerById(playerId).getData();

        log.info("[TeamService] : Player DTO = {}", playerDto);
        log.info("[TeamService] : Player's team = {}", playerDto.getTeam());
        log.info("[TeamService] : Player's team ID = {}",
                playerDto.getTeam() != null ? playerDto.getTeam().getId() : "null");

        Long currentTeamId = playerDto.getTeam() != null ? playerDto.getTeam().getId() : null;

        if (!Objects.equals(currentTeamId, teamId)) {
            log.warn("[TeamService] : Player {} is not part of team {}", playerId, teamId);
            throw new ConflictException("Player is not part of the team.");
        }

        AssignPlayerTeamRequestDto updateDto = playerMapper.toRequestDto(playerDto);
        updateDto.setTeamId(null);

        playerService.updatePlayer(playerId, updateDto);

        log.info("[TeamService] : Player {} removed from team {}", playerId, teamId);
    }

    @Override
    @Transactional
    public void transferPlayer(Long fromTeamId, Long toTeamId, Long playerId) {
        log.info("[TeamService] : Transferring player {} from team {} to team {}", playerId, fromTeamId, toTeamId);

        if (fromTeamId.equals(toTeamId)) {
            log.warn("[TeamService] : Cannot transfer player to the same team");
            throw new ConflictException("Cannot transfer player to the same team.");
        }

        findById(fromTeamId);
        findById(toTeamId);

        PlayerResponseDto player = playerService.getPlayerById(playerId).getData();

        if (player.getTeam() == null || player.getTeam().getId() == null) {
            log.warn("[TeamService] : Player is not assigned to any team");
            throw new ConflictException("Player is not assigned to any team.");
        }

        if (!fromTeamId.equals(player.getTeam().getId())) {
            log.warn("[TeamService] : Player is not assigned to the specified source team");
            throw new ConflictException("Player is not assigned to the specified source team.");
        }

        BigDecimal price = player.getMarketValue();
        TransferFundsDto transferDto = TransferFundsDto.builder()
                .fromTeamId(fromTeamId)
                .toTeamId(toTeamId)
                .amount(price)
                .build();

        financeService.transfer(transferDto);
        log.info("[TeamService] : Finance transfer of {} executed", price);

        removePlayer(fromTeamId, playerId);
        assignPlayer(toTeamId, playerId);

        log.info("[TeamService] : Player {} successfully transferred", playerId);
    }

    @Override
    @Transactional
    public void assignTeamToLeague(Long teamId, Long leagueId) {
        log.info("[TeamService] : Assigning team {} to league {}", teamId, leagueId);
        Team team = findById(teamId);
        EuropeChampionsLeague league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : League with ID {} not found", leagueId);
                    return new ResourceNotFoundException("League with ID " + leagueId + " not found.");
                });

        if (team.getLeague() != null && team.getLeague().getId().equals(leagueId)) {
            throw new ConflictException("Team is already assigned to this league.");
        }

        team.setLeague(league);
        teamRepository.save(team);
        log.info("[TeamService] : Team {} assigned to league {}", teamId, leagueId);
    }

    @Override
    @Transactional
    public void removeTeamFromLeague(Long teamId) {
        log.info("[TeamService] : Removing team {} from its league", teamId);

        Team team = findById(teamId);

        if (team.getLeague() == null) {
            log.warn("[TeamService] : Team {} is not assigned to any league", teamId);
            throw new ConflictException("Team is not assigned to any league.");
        }

        team.setLeague(null);
        teamRepository.save(team);

        log.info("[TeamService] : Team {} removed from its league", teamId);
    }

    @Override
    @Transactional
    public void deleteTeam(Long id) {
        log.info("[TeamService] : Soft deleting team {}", id);

        Team team = findById(id);

        team.setDeletedAt(Instant.now());
        teamRepository.save(team);

        log.info("[TeamService] : Team {} soft deleted", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getPlayerIdsFromTeam(Long teamId) {
        log.info("[TeamService] : Getting player IDs from team {}", teamId);
        findById(teamId);

        List<PlayerResponseDto> players = playerService.getPlayersByTeamId(teamId).getData();

        return players.stream()
                .map(PlayerResponseDto::getId)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(Long teamId) {
        log.info("[TeamService] : Getting team roster with stats for team {}", teamId);
        findById(teamId);

        List<PlayerResponseDto> players = playerService.getPlayersByTeamId(teamId).getData();

        List<PlayerWithStatsOnlyResponseDto> playerStats = players.stream()
                .map(player -> {
                    PlayerWithStatsOnlyResponseDto dto = new PlayerWithStatsOnlyResponseDto();
                    dto.setId(player.getId());
                    dto.setStrength(player.getStrength());
                    return dto;
                })
                .toList();

        TeamPlayersStatsResponseDto dto = new TeamPlayersStatsResponseDto();
        dto.setTeamId(teamId);
        dto.setPlayers(playerStats);

        return dto;
    }

    @Override
    @Transactional
    public EuropeChampionsLeague createLeague(EuropeChampionsLeague league) {
        log.info("[TeamService] : Creating league '{}'", league.getName());
        boolean leagueExists = leagueRepository.findAll().stream()
                .filter(l -> l.getDeletedAt() == null)
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(league.getName()));

        if (leagueExists) {
            log.warn("[TeamService] : League '{}' already exists", league.getName());
            throw new ConflictException("League with name '" + league.getName() + "' already exists.");
        }

        league.setTeams(new HashSet<>());
        leagueRepository.save(league);

        log.info("[TeamService] : League '{}' created successfully", league.getName());
        return league;
    }

    @Override
    @Transactional
    public EuropeChampionsLeague updateLeague(Long id, EuropeChampionsLeague updatedLeague) {
        log.info("[TeamService] : Updating league {}", id);
        EuropeChampionsLeague existing = findLeagueById(id);

        boolean nameConflict = leagueRepository.findAll().stream()
                .filter(other -> !other.getId().equals(id))
                .anyMatch(other -> other.getName().equalsIgnoreCase(updatedLeague.getName()));

        if (nameConflict) {
            log.warn("[TeamService] : Another league with name '{}' exists", updatedLeague.getName());
            throw new ConflictException("Another league with name '" + updatedLeague.getName() + "' already exists.");
        }

        existing.setName(updatedLeague.getName());
        existing.setCountry(updatedLeague.getCountry());

        leagueRepository.save(existing);
        log.info("[TeamService] : League '{}' updated successfully", updatedLeague.getName());
        return existing;
    }

    @Override
    @Transactional
    public void deleteLeague(Long id) {
        log.info("[TeamService] : Soft deleting league {}", id);

        EuropeChampionsLeague league = leagueRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : League with ID {} not found", id);
                    return new ResourceNotFoundException("League with ID " + id + " not found.");
                });

        teamRepository.findAll().stream()
                .filter(team -> team.getLeague() != null && team.getLeague().getId().equals(id))
                .forEach(team -> {
                    team.setLeague(null);
                    teamRepository.save(team);
                });

        league.setDeletedAt(Instant.now());
        leagueRepository.save(league);

        log.info("[TeamService] : League {} soft deleted", id);
    }

    @Override
    @Transactional(readOnly = true)
    public EuropeChampionsLeague findLeagueById(Long id) {
        log.info("[TeamService] : Finding league by ID {}", id);
        return leagueRepository.findById(id)
                .filter(league -> league.getDeletedAt() == null)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : League with ID {} not found", id);
                    return new ResourceNotFoundException("League with ID " + id + " not found.");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<EuropeChampionsLeague> findAllLeagues() {
        log.info("[TeamService] : Fetching all active leagues");
        return leagueRepository.findAll().stream()
                .filter(league -> league.getDeletedAt() == null)
                .toList();
    }
}