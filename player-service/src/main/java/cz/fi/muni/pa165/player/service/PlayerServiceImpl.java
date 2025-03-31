package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.player.data.model.Player;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerServiceImpl(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public Player create(Player player) {
        UUID id = UUID.randomUUID();
        player.setId(id);
        playerRepository.save(player);
        log.info("[PlayerService] Player created with ID: {}", id);
        return player;
    }

    @Override
    public Player update(UUID id, Player updatedPlayer) {
        if (!playerRepository.existsById(id)) {
            log.warn("[PlayerService] Update failed. Player with ID {} not found", id);
            throw new ResourceNotFoundException("Player not found with ID: " + id);
        }
        updatedPlayer.setId(id);
        playerRepository.save(updatedPlayer);
        log.info("[PlayerService] Player with ID {} updated successfully", id);
        return updatedPlayer;
    }

    @Override
    public Player findById(UUID id) {
        log.info("[PlayerService] Finding player with ID: {}", id);
        return playerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[PlayerService] Player with ID {} not found", id);
                    return new ResourceNotFoundException("Player with ID " + id + " not found.");
                });
    }

    @Override
    public List<Player> findAll() {
        log.info("[PlayerService] Retrieving all players");
        return playerRepository.findAll();
    }

    @Override
    public void delete(UUID id) {
        if (!playerRepository.existsById(id)) {
            log.warn("[PlayerService] Delete failed. Player with ID {} not found", id);
            throw new ResourceNotFoundException("Player with ID " + id + " not found.");
        }
        playerRepository.delete(id);
        log.info("[PlayerService] Player with ID {} deleted", id);
    }

    @Override
    public List<Player> findByTeamId(UUID teamId) {
        log.info("[PlayerService] Retrieving players for team ID: {}", teamId);
        return playerRepository.findByTeamId(teamId);
    }

    @Override
    public List<Player> findFreeAgents() {
        log.info("[PlayerService] Retrieving free agent players (unassigned)");
        return playerRepository.findAll().stream()
                .filter(player -> player.getTeam() == null)
                .toList();
    }
}