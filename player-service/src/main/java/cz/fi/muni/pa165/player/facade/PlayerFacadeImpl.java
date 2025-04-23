package cz.fi.muni.pa165.player.facade;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.mappers.PlayerMapper;
import cz.fi.muni.pa165.player.service.PlayerService;
import cz.fi.muni.pa165.player.service.TeamServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PlayerFacadeImpl implements PlayerFacade {

    private final PlayerService playerService;
    private final TeamServiceClient teamService;
    private final PlayerMapper mapper;

    @Autowired
    public PlayerFacadeImpl(PlayerService playerService, TeamServiceClient teamService, PlayerMapper mapper) {
        this.playerService = playerService;
        this.teamService = teamService;
        this.mapper = mapper;
    }

    @Override
    public PlayerShortDto create(UpsertPlayerRequestDto dto) {
        log.info("[PlayerFacade] - Creating new player: {} {}", dto.getFirstName(), dto.getLastName());

        if (dto.getTeamId() != null) {
            log.info("[PlayerFacade] - Verifying existence of team with ID: {}", dto.getTeamId());
            teamService.getSimpleTeamById(dto.getTeamId());
        }

        Player player = mapper.toModel(dto);
        Player created = playerService.create(player);
        PlayerShortDto response = mapper.toShortDto(created);

        log.debug("[PlayerFacade] - Successfully created player with ID: {}", response.getId());
        return response;
    }

    @Override
    public PlayerResponseDto update(Long id, UpsertPlayerRequestDto dto) {
        log.info("[PlayerFacade] - Updating player with ID: {}", id);

        if (dto.getTeamId() != null) {
            log.info("[PlayerFacade] - Verifying existence of team with ID: {}", dto.getTeamId());
            teamService.getSimpleTeamById(dto.getTeamId());
        }

        Player updatedPlayer = mapper.toModel(dto);
        Player updated = playerService.update(id, updatedPlayer);
        PlayerResponseDto response = mapper.toDto(updated);

        if (updated.getTeamId() != null) {
            TeamSimpleResponseDto teamDto = teamService.getSimpleTeamById(updated.getTeamId()).getData();
            response.setTeam(teamDto);
        }

        log.debug("[PlayerFacade] - Successfully updated player with ID: {}", response.getId());
        return response;
    }

    @Override
    public PlayerResponseDto findById(Long id) {
        log.info("[PlayerFacade] - Finding player with ID: {}", id);

        Player player = playerService.findById(id);
        PlayerResponseDto playerResponseDto = mapper.toDto(player);

        if (player.getTeamId() != null) {
            TeamSimpleResponseDto teamDto = teamService.getSimpleTeamById(player.getTeamId()).getData();
            playerResponseDto.setTeam(teamDto);
        }

        return playerResponseDto;
    }

    @Override
    public List<PlayerResponseDto> findAll() {
        log.info("[PlayerFacade] - Retrieving all players");
        List<Player> players = playerService.findAll();
        return enrichPlayersWithTeams(players);
    }

    @Override
    public void delete(Long id) {
        log.info("[PlayerFacade] - Deleting player with ID: {}", id);
        playerService.delete(id);
        log.debug("[PlayerFacade] - Player with ID {} deleted", id);
    }

    @Override
    public List<PlayerResponseDto> findByTeamId(Long teamId) {
        log.info("[PlayerFacade] - Retrieving players by team ID: {}", teamId);
        List<Player> players = playerService.findByTeamId(teamId);
        return enrichPlayersWithTeams(players);
    }

    @Override
    public List<PlayerResponseDto> findFreeAgents() {
        log.info("[PlayerFacade] - Retrieving free agents");
        List<Player> players = playerService.findFreeAgents();
        return enrichPlayersWithTeams(players);
    }

    /**
     * Helper method to map list of players to PlayerResponseDto
     * and batch-fetch teams info efficiently.
     */
    private List<PlayerResponseDto> enrichPlayersWithTeams(List<Player> players) {
        if (players.isEmpty()) return List.of();

        List<Long> teamIds = players.stream()
                .map(Player::getTeamId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Long, TeamSimpleResponseDto> teamMap;
        if (!teamIds.isEmpty()) {
            log.info("[PlayerFacade] - Fetching team infos for team IDs: {}", teamIds);
            List<TeamSimpleResponseDto> teams = teamService.getTeamsByIds(teamIds).getData();
            teamMap = teams.stream()
                    .collect(Collectors.toMap(TeamSimpleResponseDto::getId, Function.identity()));
        } else {
            teamMap = Map.of();
        }

        return players.stream()
                .map(player -> {
                    PlayerResponseDto dto = mapper.toDto(player);
                    if (player.getTeamId() != null) {
                        dto.setTeam(teamMap.get(player.getTeamId()));
                    }
                    return dto;
                })
                .toList();
    }
}