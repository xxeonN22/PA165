package cz.fi.muni.pa165.player.facade;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;

import java.util.List;

/**
 * Facade interface for handling high-level operations related to players.
 * Provides simplified access to player creation, update, retrieval, and assignment logic.
 */
public interface PlayerFacade {

    /**
     * Creates a new player.
     *
     * @param dto the player request DTO containing player information
     * @return the created player response DTO
     */
    PlayerShortDto create(UpsertPlayerRequestDto dto);

    /**
     * Updates an existing player by ID.
     *
     * @param id  the ID of the player to update
     * @param dto the player request DTO with updated information
     * @return the updated player response DTO
     */
    PlayerResponseDto update(Long id, UpsertPlayerRequestDto dto);

    /**
     * Finds a player by their unique ID.
     *
     * @param id the ID of the player
     * @return the player response DTO
     */
    PlayerResponseDto findById(Long id);

    /**
     * Retrieves a list of all players.
     *
     * @return list of player response DTOs
     */
    List<PlayerResponseDto> findAll();

    /**
     * Deletes a player by their unique ID.
     *
     * @param id the ID of the player to delete
     */
    void delete(Long id);

    /**
     * Retrieves all players assigned to a specific team.
     *
     * @param teamId the ID of the team
     * @return list of players in the team
     */
    List<PlayerResponseDto> findByTeamId(Long teamId);

    /**
     * Retrieves all players who are not assigned to any team (free agents).
     *
     * @return list of free agent players
     */
    List<PlayerResponseDto> findFreeAgents();
}