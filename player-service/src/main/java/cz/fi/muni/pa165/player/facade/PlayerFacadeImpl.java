package cz.fi.muni.pa165.player.facade;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.mappers.PlayerMapper;
import cz.fi.muni.pa165.player.service.PlayerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PlayerFacadeImpl implements PlayerFacade {

    private final PlayerService playerService;
    private final PlayerMapper mapper;

    @Autowired
    public PlayerFacadeImpl(PlayerService playerService, PlayerMapper mapper) {
        this.playerService = playerService;
        this.mapper = mapper;
    }

    @Override
    public PlayerShortDto create(UpsertPlayerRequestDto dto) {
        log.info("[PlayerFacade] - Creating new player: {} {}", dto.getFirstName(), dto.getLastName());
        Player player = mapper.toModel(dto);
        Player created = playerService.create(player);
        PlayerShortDto response = mapper.toShortDto(created);
        log.debug("[PlayerFacade] - Successfully created player with ID: {}", response.getId());
        return response;
    }

    @Override
    public PlayerResponseDto update(Long id, UpsertPlayerRequestDto dto) {
        log.info("[PlayerFacade] - Updating player with ID: {}", id);
        Player updatedPlayer = mapper.toModel(dto);
        Player updated = playerService.update(id, updatedPlayer);
        PlayerResponseDto response = mapper.toDto(updated);
        log.debug("[PlayerFacade] - Successfully updated player with ID: {}", response.getId());
        return response;
    }

    @Override
    public PlayerResponseDto findById(Long id) {
        log.info("[PlayerFacade] - Finding player with ID: {}", id);
        return mapper.toDto(playerService.findById(id));
    }

    @Override
    public List<PlayerResponseDto> findAll() {
        log.info("[PlayerFacade] - Retrieving all players");
        return playerService.findAll().stream()
                .map(mapper::toDto)
                .toList();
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
        return playerService.findByTeamId(teamId).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<PlayerResponseDto> findFreeAgents() {
        log.info("[PlayerFacade] - Retrieving free agents");
        return playerService.findFreeAgents().stream()
                .map(mapper::toDto)
                .toList();
    }
}