package cz.fi.muni.pa165.player.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.player.config.OpenApiConfig;
import cz.fi.muni.pa165.player.facade.PlayerFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(path = "/players", produces = MediaType.APPLICATION_JSON_VALUE)
public class PlayerController {

    private final PlayerFacade playerFacade;

    public PlayerController(PlayerFacade playerFacade) {
        this.playerFacade = playerFacade;
    }

    @Operation(summary = "Create a new player", tags = {"Player Management"})
    @ApiResponse(responseCode = "201", description = "Player successfully created")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping
    public ResponseEntity<ApiResponseDto<PlayerShortDto>> create(@Valid @RequestBody UpsertPlayerRequestDto dto) {
        log.info("[PlayerController] POST /players - Creating player: {} {}", dto.getFirstName(), dto.getLastName());
        PlayerShortDto response = playerFacade.create(dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("Player created successfully", response));
    }

    @Operation(summary = "Update a player", tags = {"Player Management"})
    @ApiResponse(responseCode = "200", description = "Player successfully updated")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PutMapping("/{playerId}")
    public ResponseEntity<ApiResponseDto<PlayerResponseDto>> update(
            @Parameter(description = "Player ID", required = true) @PathVariable Long playerId,
            @Valid @RequestBody UpsertPlayerRequestDto dto) {
        log.info("[PlayerController] PUT /players/{} - Updating player", playerId);
        PlayerResponseDto response = playerFacade.update(playerId, dto);
        return ResponseEntity.ok(ApiResponseDto.ok("Player updated successfully", response));
    }

    @Operation(summary = "Delete a player", tags = {"Player Management"})
    @ApiResponse(responseCode = "204", description = "Player successfully deleted")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @DeleteMapping("/{playerId}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Player ID", required = true) @PathVariable Long playerId) {
        log.info("[PlayerController] DELETE /players/{} - Deleting player", playerId);
        playerFacade.delete(playerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get player by ID", tags = {"Player Retrieval"})
    @ApiResponse(responseCode = "200", description = "Player found",
            content = @Content(schema = @Schema(implementation = PlayerResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{playerId}")
    public ResponseEntity<ApiResponseDto<PlayerResponseDto>> getById(
            @Parameter(description = "Player ID", required = true) @PathVariable Long playerId) {
        log.info("[PlayerController] GET /players/{} - Retrieving player", playerId);
        PlayerResponseDto response = playerFacade.findById(playerId);
        return ResponseEntity.ok(ApiResponseDto.ok("Player retrieved successfully", response));
    }

    @Operation(summary = "Get all players", tags = {"Player Retrieval"})
    @ApiResponse(responseCode = "200", description = "List of all players",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<PlayerResponseDto>>> getAll() {
        log.info("[PlayerController] GET /players - Retrieving all players");
        List<PlayerResponseDto> players = playerFacade.findAll();
        return ResponseEntity.ok(ApiResponseDto.ok("Players retrieved successfully", players));
    }

    @Operation(summary = "Get players by team ID", tags = {"Player Retrieval"})
    @ApiResponse(responseCode = "200", description = "List of players in the team",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping("/team/{teamId}")
    public ResponseEntity<ApiResponseDto<List<PlayerResponseDto>>> getByTeam(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {
        log.info("[PlayerController] GET /players/team/{} - Retrieving players for team", teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Players by team retrieved", playerFacade.findByTeamId(teamId)));
    }

    @Operation(summary = "Get all free agent players (unassigned)", tags = {"Player Retrieval"})
    @ApiResponse(responseCode = "200", description = "List of free agent players",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping("/free-agents")
    public ResponseEntity<ApiResponseDto<List<PlayerResponseDto>>> getFreeAgents() {
        log.info("[PlayerController] GET /players/free-agents - Retrieving free agents");
        return ResponseEntity.ok(ApiResponseDto.ok("Free agents retrieved", playerFacade.findFreeAgents()));
    }
}