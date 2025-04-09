package cz.fi.muni.pa165.player.data.repository;

import cz.fi.muni.pa165.data.model.Player;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class PlayerRepository {

    private final Map<Long, Player> players = new HashMap<>();

    public Optional<Player> findById(Long id) {
        return Optional.ofNullable(players.get(id));
    }

    public List<Player> findAll() {
        return new ArrayList<>(players.values());
    }

    public void save(Player player) {
        players.put(player.getId(), player);
    }

    public void delete(Long id) {
        players.remove(id);
    }

    public List<Player> findByTeamId(Long teamId) {
        return players.values().stream()
                .filter(player -> player.getTeam() != null && player.getTeam().getId().equals(teamId))
                .toList();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean existsById(Long id) {
        return players.containsKey(id);
    }
}