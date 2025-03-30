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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TeamServiceImpl implements TeamService {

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
        boolean nameExistsInLeague = teamRepository.findAll().stream()
                .filter(existing -> existing.getLeague() != null && team.getLeague() != null)
                .anyMatch(existing ->
                        existing.getName().equalsIgnoreCase(team.getName()) &&
                                existing.getLeague().getId().equals(team.getLeague().getId())
                );

        if (nameExistsInLeague) {
            throw new ConflictException("Team with name '" + team.getName() +
                    "' already exists in this league.");
        }

        team.setId(UUID.randomUUID());
        team.setPlayers(new ArrayList<>());
        teamRepository.save(team);
        return team;
    }

    @Override
    public Team updateTeam(UUID id, Team updatedTeam) {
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
            throw new ConflictException("Another team with name '" + updatedTeam.getName() +
                    "' already exists in this league.");
        }

        existing.setName(updatedTeam.getName());
        existing.setBudget(updatedTeam.getBudget());

        teamRepository.save(existing);
        return existing;
    }

    @Override
    public Team findById(UUID id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team with ID " + id + " not found."));
    }

    @Override
    public Team findByManagerId(UUID managerId) {
        return teamRepository.findAll().stream()
                .filter(team -> team.getManager() != null && team.getManager().getId().equals(managerId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No team found for manager ID " + managerId));
    }

    @Override
    public List<Team> findAll() {
        return teamRepository.findAll();
    }

    @Override
    public List<Team> findAvailableTeams() {
        return teamRepository.findAll().stream()
                .filter(team -> team.getManager() == null)
                .toList();
    }

    @Override
    public List<Team> findByLeagueId(UUID leagueId) {
        return teamRepository.findAll().stream()
                .filter(team -> team.getLeague() != null && team.getLeague().getId().equals(leagueId))
                .toList();
    }

    @Override
    public void assignManager(UUID teamId, UUID managerId) {
        Team team = findById(teamId);
        Manager manager = managerRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager with ID " + managerId + " not found."));

        if (team.getManager() != null) {
            throw new ConflictException("Team already has a manager.");
        }

        if (manager.getTeam() != null) {
            throw new ConflictException("Manager is already assigned to another team.");
        }

        team.setManager(manager);
        manager.setTeam(team);

        teamRepository.save(team);
        managerRepository.save(manager);
    }

    @Override
    public void removeManager(UUID teamId) {
        Team team = findById(teamId);
        Manager manager = team.getManager();

        if (manager != null) {
            team.setManager(null);
            manager.setTeam(null);
            managerRepository.save(manager);
        }

        teamRepository.save(team);
    }

    @Override
    public void assignPlayer(UUID teamId, UUID playerId) {
        Team team = findById(teamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player with ID " + playerId + " not found."));

        if (player.getTeam() != null) {
            throw new ConflictException("Player is already assigned to a team.");
        }

        if (team.getPlayers().stream().anyMatch(p -> p.getId().equals(playerId))) {
            throw new ConflictException("Player is already in the team.");
        }

        player.setTeam(team);
        team.getPlayers().add(player);

        playerRepository.save(player);
        teamRepository.save(team);
    }

    @Override
    public void removePlayer(UUID teamId, UUID playerId) {
        Team team = findById(teamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found"));

        if (!team.getPlayers().contains(player)) {
            throw new ConflictException("Player is not part of the team.");
        }

        team.getPlayers().remove(player);
        player.setTeam(null);

        playerRepository.save(player);
        teamRepository.save(team);
    }

    @Override
    public void transferPlayer(UUID fromTeamId, UUID toTeamId, UUID playerId) {
        if (fromTeamId.equals(toTeamId)) {
            throw new ConflictException("Cannot transfer player to the same team.");
        }

        Team fromTeam = findById(fromTeamId);
        findById(toTeamId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player with ID " + playerId + " not found."));

        if (!fromTeam.getPlayers().contains(player)) {
            throw new ConflictException("Player is not part of the source team.");
        }

        if (player.getTeam() != null && !player.getTeam().getId().equals(fromTeamId)) {
            throw new ConflictException("Player is not assigned to the specified source team.");
        }

        removePlayer(fromTeamId, playerId);
        assignPlayer(toTeamId, playerId);
    }

    @Override
    public void assignTeamToLeague(UUID teamId, UUID leagueId) {
        Team team = findById(teamId);
        EuropeChampionsLeague league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new ResourceNotFoundException("League with ID " + leagueId + " not found."));

        team.setLeague(league);
        teamRepository.save(team);
    }

    @Override
    public void deleteTeam(UUID id) {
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
    }


    @Override
    public List<UUID> getPlayerIdsFromTeam(UUID teamId) {
        Team team = findById(teamId);
        return team.getPlayers().stream()
                .map(Player::getId)
                .toList();
    }

    @Override
    public TeamPlayersStatsResponseDto getTeamRosterWithStats(UUID teamId) {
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
        boolean leagueExists = leagueRepository.findAll().stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(league.getName()));

        if (leagueExists) {
            throw new ConflictException("League with name '" + league.getName() + "' already exists.");
        }

        league.setId(UUID.randomUUID());
        league.setTeams(new ArrayList<>());
        leagueRepository.save(league);

        return league;
    }

    @Override
    public EuropeChampionsLeague updateLeague(UUID id, EuropeChampionsLeague updatedLeague) {
        EuropeChampionsLeague existing = findLeagueById(id);

        boolean nameConflict = leagueRepository.findAll().stream()
                .filter(other -> !other.getId().equals(id))
                .anyMatch(other -> other.getName().equalsIgnoreCase(updatedLeague.getName()));

        if (nameConflict) {
            throw new ConflictException("Another league with name '" + updatedLeague.getName() + "' already exists.");
        }

        existing.setName(updatedLeague.getName());
        existing.setCountry(updatedLeague.getCountry());

        leagueRepository.save(existing);
        return existing;
    }

    @Override
    public void deleteLeague(UUID id) {
        leagueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("League with ID " + id + " not found."));

        teamRepository.findAll().stream()
                .filter(team -> team.getLeague() != null && team.getLeague().getId().equals(id))
                .forEach(team -> {
                    team.setLeague(null);
                    teamRepository.save(team);
                });

        leagueRepository.delete(id);
    }

    @Override
    public EuropeChampionsLeague findLeagueById(UUID id) {
        return leagueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("League with ID " + id + " not found."));
    }

    @Override
    public List<EuropeChampionsLeague> findAllLeagues() {
        return leagueRepository.findAll();
    }
}