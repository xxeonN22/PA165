package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.team.api.dto.AssignPlayerTeamRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

/**
 * Feign client for communication with the Player Service.
 * Provides methods to retrieve and update player information remotely.
 */
@FeignClient(name = "player-service", url = "${player.service.url}")
public interface PlayerServiceClient {

    /**
     * Retrieves a player by their unique ID.
     *
     * @param playerId the UUID of the player
     * @return an API response containing the player's data
     */
    @GetMapping("/players/{playerId}")
    ApiResponseDto<PlayerResponseDto> getPlayerById(@PathVariable("playerId") UUID playerId);


    /**
     * Retrieves all players assigned to a specific team.
     *
     * @param teamId the UUID of the team
     * @return an API response containing the list of players
     */
    @GetMapping("/players/team/{teamId}")
    ApiResponseDto<List<PlayerResponseDto>> getPlayersByTeamId(@PathVariable("teamId") UUID teamId);

    /**
     * Unassigns all players from a specific team.
     * Typically used when deleting or resetting a team.
     *
     * @param teamId the UUID of the team
     */
    @PutMapping("/players/unassign-from-team/{teamId}")
    void unassignPlayersFromTeam(@PathVariable("teamId") UUID teamId);

    /**
     * Updates the information of a specific player.
     *
     * @param playerId the UUID of the player to update
     * @param dto      the updated player data
     * @return an API response containing the updated player
     */
    @PutMapping("/players/{playerId}")
    ApiResponseDto<PlayerResponseDto> updatePlayer(
            @PathVariable("playerId") UUID playerId,
            @RequestBody AssignPlayerTeamRequestDto dto);
}