package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamServiceClient teamService;

    @Autowired
    public PlayerServiceImpl(PlayerRepository playerRepository, TeamServiceClient teamService) {
        this.playerRepository = playerRepository;
        this.teamService = teamService;
    }

    @Override
    @Transactional(readOnly = true)
    public Player findById(Long id) {
        log.info("[PlayerService] Finding player with ID: {}", id);
        return playerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[PlayerService] Player with ID {} not found", id);
                    return new ResourceNotFoundException("Player with ID " + id + " not found.");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> findByTeamId(Long teamId) {
        log.info("[PlayerService] Retrieving players for team ID: {}", teamId);

        return playerRepository.findByTeamId(teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> findFreeAgents() {
        log.info("[PlayerService] Retrieving free agent players (unassigned)");
        return playerRepository.findByTeamIdIsNull();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Player> findAll() {
        log.info("[PlayerService] Retrieving all players");
        return playerRepository.findAll();
    }

    @Override
    @Transactional
    public Player create(Player player) {
        Player saved = playerRepository.save(player);
        log.info("[PlayerService] Player created with ID: {}", saved.getId());

        return saved;
    }

    @Override
    @Transactional
    public Player update(Long id, Player updatedPlayer) {
        Player existingPlayer = findById(id);

        updatedPlayer.setId(existingPlayer.getId());
        playerRepository.save(updatedPlayer);
        log.info("[PlayerService] Player with ID {} updated successfully", id);

        return updatedPlayer;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Player existingPlayer = findById(id);

        playerRepository.delete(existingPlayer);
        log.info("[PlayerService] Player with ID {} deleted", id);
    }
}