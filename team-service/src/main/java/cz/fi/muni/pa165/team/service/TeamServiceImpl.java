package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.team.api.dto.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.team.api.dto.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.model.Manager;
import cz.fi.muni.pa165.team.data.model.Player;
import cz.fi.muni.pa165.team.data.model.Team;
import cz.fi.muni.pa165.team.data.repository.EuropeChampionsLeagueRepository;
import cz.fi.muni.pa165.team.data.repository.ManagerRepository;
import cz.fi.muni.pa165.team.data.repository.PlayerRepository;
import cz.fi.muni.pa165.team.data.repository.TeamRepository;
import cz.fi.muni.pa165.team.exceptions.ConflictException;
import cz.fi.muni.pa165.team.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TeamServiceImpl implements TeamService {

    private static final Logger log = LoggerFactory.getLogger(TeamServiceImpl.class);
    private final TeamRepository teamRepository;
    private final EuropeChampionsLeagueRepository leagueRepository;
    private final PlayerRepository playerRepository;
    private final ManagerRepository managerRepository;

    @Autowired
    public TeamServiceImpl(TeamRepository teamRepository,
                           EuropeChampionsLeagueRepository leagueRepository,
                           PlayerRepository playerRepository,
                           ManagerRepository managerRepository) {
        this.teamRepository = teamRepository;
        this.leagueRepository = leagueRepository;
        this.playerRepository = playerRepository;
        this.managerRepository = managerRepository;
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

        team.setId(UUID.randomUUID());
        team.setPlayers(new ArrayList<>());
        teamRepository.save(team);
        log.info("[TeamService] : Team '{}' created successfully", team.getName());
        return team;
    }

    @Override
    public Team updateTeam(UUID id, Team updatedTeam) {
        log.info("[TeamService] : Updating team with ID {}", id);
        Team existing = findById(id);
        UUID leagueId = existing.getLeague() != null ? existing.getLeague().getId() : null;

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
    public Team findById(UUID id) {
        log.info("[TeamService] : Finding team by ID {}", id);
        return teamRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Team with ID {} not found", id);
                    return new ResourceNotFoundException("Team with ID " + id + " not found.");
                });
    }

    @Override
    public Team findByManagerId(UUID managerId) {
        log.info("[TeamService] : Finding team by manager ID {}", managerId);
        return teamRepository.findAll().stream()
                .filter(team -> team.getManager() != null && team.getManager().getId().equals(managerId))
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("[TeamService] : No team found for manager ID {}", managerId);
                    return new ResourceNotFoundException("No team found for manager ID " + managerId);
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
    public List<Team> findByLeagueId(UUID leagueId) {
        log.info("[TeamService] : Finding teams by league ID {}", leagueId);
        return teamRepository.findAll().stream()
                .filter(team -> team.getLeague() != null && team.getLeague().getId().equals(leagueId))
                .toList();
    }

    @Override
    public void assignManager(UUID teamId, UUID managerId) {
        log.info("[TeamService] : Assigning manager {} to team {}", managerId, teamId);
        Team team = findById(teamId);
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Manager with ID {} not found", managerId);
                    return new ResourceNotFoundException("Manager with ID " + managerId + " not found.");
                });

        if (team.getManager() != null) {
            log.warn("[TeamService] : Team already has a manager");
            throw new ConflictException("Team already has a manager.");
        }

        if (manager.getTeam() != null) {
            log.warn("[TeamService] : Manager already assigned to another team");
            throw new ConflictException("Manager is already assigned to another team.");
        }

        team.setManager(manager);
        manager.setTeam(team);

        teamRepository.save(team);
        managerRepository.save(manager);
        log.info("[TeamService] : Manager {} assigned to team {}", managerId, teamId);
    }

    @Override
    public void removeManager(UUID teamId) {
        log.info("[TeamService] : Removing manager from team {}", teamId);
        Team team = findById(teamId);
        Manager manager = team.getManager();

        if (manager != null) {
            team.setManager(null);
            manager.setTeam(null);
            managerRepository.save(manager);
        }

        teamRepository.save(team);
        log.info("[TeamService] : Manager removed from team {}", teamId);
    }

    @Override
    public void assignPlayer(UUID teamId, UUID playerId) {
        log.info("[TeamService] : Assigning player {} to team {}", playerId, teamId);
        Team team = findById(teamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Player with ID {} not found", playerId);
                    return new ResourceNotFoundException("Player with ID " + playerId + " not found.");
                });

        if (player.getTeam() != null) {
            log.warn("[TeamService] : Player already assigned to a team");
            throw new ConflictException("Player is already assigned to a team.");
        }

        if (team.getPlayers().stream().anyMatch(p -> p.getId().equals(playerId))) {
            log.warn("[TeamService] : Player already in the team");
            throw new ConflictException("Player is already in the team.");
        }

        player.setTeam(team);
        team.getPlayers().add(player);

        playerRepository.save(player);
        teamRepository.save(team);
        log.info("[TeamService] : Player {} assigned to team {}", playerId, teamId);
    }

    @Override
    public void removePlayer(UUID teamId, UUID playerId) {
        log.info("[TeamService] : Removing player {} from team {}", playerId, teamId);
        Team team = findById(teamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Player not found");
                    return new ResourceNotFoundException("Player not found");
                });

        if (!team.getPlayers().contains(player)) {
            log.warn("[TeamService] : Player is not part of the team");
            throw new ConflictException("Player is not part of the team.");
        }

        team.getPlayers().remove(player);
        player.setTeam(null);

        playerRepository.save(player);
        teamRepository.save(team);
        log.info("[TeamService] : Player {} removed from team {}", playerId, teamId);
    }

    @Override
    public void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId) {
        log.info("[TeamService] : Transferring player {} from team {} to team {}", playerId, fromTeamId, toTeamId);
        if (fromTeamId.equals(toTeamId)) {
            log.warn("[TeamService] : Cannot transfer player to the same team");
            throw new ConflictException("Cannot transfer player to the same team.");
        }

        Team fromTeam = findById(fromTeamId);
        findById(toTeamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> {
                    log.warn("[TeamService] : Player with ID {} not found", playerId);
                    return new ResourceNotFoundException("Player with ID " + playerId + " not found.");
                });

        if (!fromTeam.getPlayers().contains(player)) {
            log.warn("[TeamService] : Player is not part of the source team");
            throw new ConflictException("Player is not part of the source team.");
        }

        if (player.getTeam() != null && !player.getTeam().getId().equals(fromTeamId)) {
            log.warn("[TeamService] : Player is not assigned to the specified source team");
            throw new ConflictException("Player is not assigned to the specified source team.");
        }

        removePlayer(fromTeamId, playerId);
        assignPlayer(toTeamId, playerId);
        log.info("[TeamService] : Player {} successfully transferred", playerId);
    }

    @Override
    public void assignTeamToLeague(UUID teamId, UUID leagueId) {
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
    public void deleteTeam(UUID id) {
        log.info("[TeamService] : Deleting team {}", id);
        Team team = findById(id);

        if (team.getPlayers() != null) {
            team.getPlayers().forEach(player -> {
                player.setTeam(null);
                playerRepository.save(player);
            });
        }

        if (team.getManager() != null) {
            Manager manager = team.getManager();
            manager.setTeam(null);
            managerRepository.save(manager);
        }

        teamRepository.delete(id);
        log.info("[TeamService] : Team {} deleted successfully", id);
    }

    @Override
    public List<UUID> getPlayerIdsFromTeam(UUID teamId) {
        log.info("[TeamService] : Getting player IDs from team {}", teamId);
        Team team = findById(teamId);
        return team.getPlayers().stream()
                .map(Player::getId)
                .toList();
    }

    @Override
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId) {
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

        league.setId(UUID.randomUUID());
        league.setTeams(new ArrayList<>());
        leagueRepository.save(league);

        log.info("[TeamService] : League '{}' created successfully", league.getName());
        return league;
    }

    @Override
    public EuropeChampionsLeague updateLeague(UUID id, EuropeChampionsLeague updatedLeague) {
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
    public void deleteLeague(UUID id) {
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
    public EuropeChampionsLeague findLeagueById(UUID id) {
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