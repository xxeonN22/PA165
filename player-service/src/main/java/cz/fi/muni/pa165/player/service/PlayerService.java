package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.player.data.model.Player;

import java.util.List;
import java.util.UUID;

public interface PlayerService {

    Player create(Player player);

    Player update(UUID id, Player updatedPlayer);

    Player findById(UUID id);

    List<Player> findAll();

    void delete(UUID id);

    List<Player> findByTeamId(UUID teamId);

    List<Player> findFreeAgents();
}