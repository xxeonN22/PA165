package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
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
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.mappers.ManagerMapper;
import cz.fi.muni.pa165.team.mappers.PlayerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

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
    public Team createTeam(Team team) {
        log.info("[TeamService] : Creating team {}", team.getName());
        boolean nameExistsInLeague = teamRepository.findAll().stream()
                .filter(existing -> existing.getLeague() != null && team.getLeague() != null)
                .anyMatch(existing ->
                        existing.getName().equalsIgnoreCase(team.getName()) &&
                                existing.getLeague().getId().equals(team.getLeague().getId())
                );

        if (nameExistsInLeague) {
            log.warn("[TeamService] : Team with name '{}' already exists in the league", team.getName());
            throw new ConflictException("Team with name '" + team.getName() + "' already exists in this league.");
        }

        Long id = 1L;
        team.setId(id);

        team.setPlayers(new HashSet<>());
        teamRepository.save(team);
        log.info("[TeamService] : Team '{}' created successfully", team.getName());
        return team;
    }

    @Override
    public Team updateTeam(Long id, Team updatedTeam) {
        log.info("[TeamService] : Updating team with ID {}", id);
        Team existing = findById(id);
        Long leagueId = existing.getLeague() != null ? existing.getLeague().getId() : null;

        boolean nameConflictInLeague = teamRepository.findAll().stream()
                .filter(other -> !other.getId().equals(id))
                .filter(other -> other.getLeague() != null && leagueId != null)
                .anyMatch(other ->
                        other.getName().equalsIgnoreCase(updatedTeam.getName()) &&
                                other.getLeague().getId().equals(leagueId)
                );

        if (nameConflictInLeague) {
            log.warn("[TeamService] : Name conflict detected for team '{}'", updatedTeam.getName());
            throw new ConflictException("Another team with name '" + updatedTeam.getName() + "' already exists in this league.");
        }

        existing.setName(updatedTeam.getName());
        existing.setBudget(updatedTeam.getBudget());
        teamRepository.save(existing);
        log.info("[TeamService] : Team '{}' updated successfully", updatedTeam.getName());
        return existing;
    }

    @Override
    public Team findById(Long id) {
        log.info("[TeamService] : Finding team by ID {}", id);
        return teamRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Team with ID {} not found", id);
                    return new ResourceNotFoundException("Team with ID " + id + " not found.");
                });
    }

    @Override
    public List<Team> findAll() {
        log.info("[TeamService] : Fetching all teams");
        return teamRepository.findAll();
    }

    @Override
    public List<Team> findAvailableTeams() {
        log.info("[TeamService] : Fetching available teams");
        return teamRepository.findAll().stream()
                .filter(team -> team.getManager() == null)
                .toList();
    }

    @Override
    public List<Team> findByLeagueId(Long leagueId) {
        log.info("[TeamService] : Finding teams by league ID {}", leagueId);
        return teamRepository.findAll().stream()
                .filter(team -> team.getLeague() != null && team.getLeague().getId().equals(leagueId))
                .toList();
    }

    @Override
    public void assignManager(Long teamId, Long managerId) {
        log.info("[TeamService] : Assigning manager {} to team {}", managerId, teamId);

        Team team = findById(teamId);

        if (team.getManager() != null) {
            log.warn("[TeamService] : Team already has a manager");
            throw new ConflictException("Team already has a manager.");
        }

        UserResponseDto userDto = userService.getUserById(managerId).getData();

        if (!"MANAGER".equalsIgnoreCase(String.valueOf(userDto.getRole()))) {
            log.warn("[TeamService] : User with ID {} is not a manager", managerId);
            throw new ConflictException("User is not a manager.");
        }

        Manager manager = managerMapper.toEntity(userDto);

        if (manager.getTeam() != null) {
            log.warn("[TeamService] : Manager is already assigned to another team");
            throw new ConflictException("Manager is already assigned to another team");
        }

        manager.setTeam(team);
        team.setManager(manager);

        teamRepository.save(team);

        log.info("[TeamService] : Manager {} assigned to team {}", managerId, teamId);
    }

    @Override
    public void removeManager(Long teamId) {
        log.info("[TeamService] : Removing manager from team {}", teamId);

        Team team = findById(teamId);

        if (team.getManager() != null) {
            team.setManager(null);
        }

        teamRepository.save(team);
        log.info("[TeamService] : Manager removed from team {}", teamId);
    }

    @Override
    public void assignPlayer(Long teamId, Long playerId) {
        log.info("[TeamService] : Assigning player {} to team {}", playerId, teamId);
        findById(teamId);

        PlayerResponseDto player = playerService.getPlayerById(playerId).getData();

        if (player.getTeam() != null && player.getTeam().getId() != null) {
            log.warn("[TeamService] : Player already assigned to a team");
            throw new ConflictException("Player is already assigned to a team.");
        }

        AssignPlayerTeamRequestDto dto = playerMapper.toRequestDto(player);
        dto.setTeamId(teamId);

        playerService.updatePlayer(playerId, dto);

        log.info("[TeamService] : Player {} assigned to team {}", playerId, teamId);
    }

    @Override
    public void removePlayer(Long teamId, Long playerId) {
        log.info("[TeamService] : Removing player {} from team {}", playerId, teamId);

        findById(teamId);

        PlayerResponseDto playerDto = playerService.getPlayerById(playerId).getData();

        if (playerDto.getTeam() == null || !playerDto.getTeam().getId().equals(teamId)) {
            log.warn("[TeamService] : Player {} is not part of team {}", playerId, teamId);
            throw new ConflictException("Player is not part of the team.");
        }

        AssignPlayerTeamRequestDto updateDto = playerMapper.toRequestDto(playerDto);
        updateDto.setTeamId(null);

        playerService.updatePlayer(playerId, updateDto);

        log.info("[TeamService] : Player {} removed from team {}", playerId, teamId);
    }

    @Override
    public void transferPlayer(Long fromTeamId, Long toTeamId, Long playerId) {
        log.info("[TeamService] : Transferring player {} from team {} to team {}", playerId, fromTeamId, toTeamId);

        if (fromTeamId.equals(toTeamId)) {
            log.warn("[TeamService] : Cannot transfer player to the same team");
            throw new ConflictException("Cannot transfer player to the same team.");
        }

        Team fromTeam = findById(fromTeamId);
        findById(toTeamId);

        PlayerResponseDto player = playerService.getPlayerById(playerId).getData();

        if (player.getTeam() == null || player.getTeam().getId() == null) {
            log.warn("[TeamService] : Player is not assigned to any team");
            throw new ConflictException("Player is not assigned to any team.");
        }

        if (fromTeam.getPlayers().stream().noneMatch(p -> p.getId().equals(playerId))) {
            log.warn("[TeamService] : Player is not part of the source team");
            throw new ConflictException("Player is not part of the source team.");
        }

        if (!fromTeam.getId().equals(player.getTeam().getId())) {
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
    public void assignTeamToLeague(Long teamId, Long leagueId) {
        log.info("[TeamService] : Assigning team {} to league {}", teamId, leagueId);
        Team team = findById(teamId);
        EuropeChampionsLeague league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : League with ID {} not found", leagueId);
                    return new ResourceNotFoundException("League with ID " + leagueId + " not found.");
                });

        team.setLeague(league);
        teamRepository.save(team);
        log.info("[TeamService] : Team {} assigned to league {}", teamId, leagueId);
    }

    @Override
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
    public void deleteTeam(Long id) {
        log.info("[TeamService] : Deleting team {}", id);

        Team team = findById(id);

        playerService.unassignPlayersFromTeam(id);

        if (team.getManager() != null) {
            team.getManager().setTeam(null);
            team.setManager(null);
        }

        teamRepository.delete(id);
        log.info("[TeamService] : Team {} deleted successfully", id);
    }

    @Override
    public List<Long> getPlayerIdsFromTeam(Long teamId) {
        log.info("[TeamService] : Getting player IDs from team {}", teamId);
        List<PlayerResponseDto> players = playerService.getPlayersByTeamId(teamId).getData();

        return players.stream()
                .map(PlayerResponseDto::getId)
                .toList();
    }

    @Override
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(Long teamId) {
        log.info("[TeamService] : Getting team roster with stats for team {}", teamId);
        Team team = findById(teamId);

        List<PlayerWithStatsOnlyResponseDto> playerStats = team.getPlayers().stream()
                .map(player -> {
                    PlayerWithStatsOnlyResponseDto dto = new PlayerWithStatsOnlyResponseDto();
                    dto.setId(player.getId());
                    dto.setStrength(player.getStrength());
                    return dto;
                })
                .toList();

        TeamPlayersStatsResponseDto dto = new TeamPlayersStatsResponseDto();
        dto.setTeamId(team.getId());
        dto.setPlayers(playerStats);

        return dto;
    }

    @Override
    public EuropeChampionsLeague createLeague(EuropeChampionsLeague league) {
        log.info("[TeamService] : Creating league '{}'", league.getName());
        boolean leagueExists = leagueRepository.findAll().stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(league.getName()));

        if (leagueExists) {
            log.warn("[TeamService] : League '{}' already exists", league.getName());
            throw new ConflictException("League with name '" + league.getName() + "' already exists.");
        }

        Long id = 1L;
        league.setId(id);

        league.setTeams(new HashSet<>());
        leagueRepository.save(league);

        log.info("[TeamService] : League '{}' created successfully", league.getName());
        return league;
    }

    @Override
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
    public void deleteLeague(Long id) {
        log.info("[TeamService] : Deleting league {}", id);
        leagueRepository.findById(id)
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

        leagueRepository.delete(id);
        log.info("[TeamService] : League {} deleted successfully", id);
    }

    @Override
    public EuropeChampionsLeague findLeagueById(Long id) {
        log.info("[TeamService] : Finding league by ID {}", id);
        return leagueRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : League with ID {} not found", id);
                    return new ResourceNotFoundException("League with ID " + id + " not found.");
                });
    }

    @Override
    public List<EuropeChampionsLeague> findAllLeagues() {
        log.info("[TeamService] : Fetching all leagues");
        return leagueRepository.findAll();
    }
}