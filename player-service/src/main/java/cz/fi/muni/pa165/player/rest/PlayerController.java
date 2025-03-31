package cz.fi.muni.pa165.player.rest;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.player.api.dto.PlayerRequestDto;
import cz.fi.muni.pa165.player.facade.PlayerFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/players")
@Tag(name = "Player API", description = "Operations related to player management")
public class PlayerController {

    private final PlayerFacade playerFacade;

    public PlayerController(PlayerFacade playerFacade) {
        this.playerFacade = playerFacade;
    }

    @Operation(summary = "Create a new player")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Player successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PostMapping
    public ResponseEntity<PlayerResponseDto> create(@Valid @RequestBody PlayerRequestDto dto) {
        log.info("[PlayerController] POST /players - Creating player: {} {}", dto.getFirstName(), dto.getLastName());
        PlayerResponseDto response = playerFacade.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update a player")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Player successfully updated"),
            @ApiResponse(responseCode = "404", description = "Player not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PutMapping("/{playerId}")
    public ResponseEntity<PlayerResponseDto> update(
            @Parameter(description = "Player ID") @PathVariable UUID playerId,
            @Valid @RequestBody PlayerRequestDto dto) {
        log.info("[PlayerController] PUT /players/{} - Updating player", playerId);
        PlayerResponseDto response = playerFacade.update(playerId, dto);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get player by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Player found"),
            @ApiResponse(responseCode = "404", description = "Player not found")
    })
    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerResponseDto> getById(
            @Parameter(description = "Player ID") @PathVariable UUID playerId) {
        log.info("[PlayerController] GET /players/{} - Retrieving player", playerId);
        PlayerResponseDto response = playerFacade.findById(playerId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get all players")
    @ApiResponse(responseCode = "200", description = "List of all players")
    @GetMapping
    public ResponseEntity<List<PlayerResponseDto>> getAll() {
        log.info("[PlayerController] GET /players - Retrieving all players");
        return ResponseEntity.ok(playerFacade.findAll());
    }

    @Operation(summary = "Delete a player")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Player successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Player not found")
    })
    @DeleteMapping("/{playerId}")
    public ResponseEntity<Void> delete(@Parameter(description = "Player ID") @PathVariable UUID playerId) {
        log.info("[PlayerController] DELETE /players/{} - Deleting player", playerId);
        playerFacade.delete(playerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get players by team ID")
    @ApiResponse(responseCode = "200", description = "List of players in the team")
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<PlayerResponseDto>> getByTeam(
            @Parameter(description = "Team ID") @PathVariable UUID teamId) {
        log.info("[PlayerController] GET /players/team/{} - Retrieving players for team", teamId);
        return ResponseEntity.ok(playerFacade.findByTeamId(teamId));
    }

    @Operation(summary = "Get all free agent players (unassigned)")
    @ApiResponse(responseCode = "200", description = "List of free agent players")
    @GetMapping("/free-agents")
    public ResponseEntity<List<PlayerResponseDto>> getFreeAgents() {
        log.info("[PlayerController] GET /players/free-agents - Retrieving free agents");
        return ResponseEntity.ok(playerFacade.findFreeAgents());
    }
}