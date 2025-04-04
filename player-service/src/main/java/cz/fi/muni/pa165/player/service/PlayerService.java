package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for handling core player-related business logic.
 */
public interface PlayerService {

    /**
     * Creates a new player.
     *
     * @param player the player entity to create
     * @return the created player
     */
    Player create(Player player);

    /**
     * Updates an existing player by ID.
     *
     * @param id             the UUID of the player to update
     * @param updatedPlayer  the player entity containing updated data
     * @return the updated player
     */
    Player update(UUID id, Player updatedPlayer);

    /**
     * Finds a player by their unique ID.
     *
     * @param id the UUID of the player
     * @return the found player
     * @throws ResourceNotFoundException if the player is not found
     */
    Player findById(UUID id);

    /**
     * Retrieves all players in the system.
     *
     * @return list of all players
     */
    List<Player> findAll();

    /**
     * Deletes a player by their ID.
     *
     * @param id the UUID of the player to delete
     */
    void delete(UUID id);

    /**
     * Retrieves all players assigned to a specific team.
     *
     * @param teamId the UUID of the team
     * @return list of players in the team
     */
    List<Player> findByTeamId(UUID teamId);

    /**
     * Retrieves all players who are not assigned to any team (free agents).
     *
     * @return list of free agent players
     */
    List<Player> findFreeAgents();
}