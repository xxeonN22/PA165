package cz.fi.muni.pa165.game.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.config.OpenApiConfig;
import cz.fi.muni.pa165.game.facade.GameFacade;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping(path = "/games", produces = MediaType.APPLICATION_JSON_VALUE)
public class GameController {

    private final GameFacade gameFacade;

    public GameController(GameFacade gameFacade) {
        this.gameFacade = gameFacade;
    }

    @Operation(summary = "Get game by ID", tags = {"Game Retrieval"})
    @ApiResponse(responseCode = "200", description = "Game retrieved",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{gameId}")
    public ResponseEntity<ApiResponseDto<GameDetailResponseDto>> getGameById(
            @Parameter(description = "Game ID") @PathVariable Long gameId) {
        log.info("[GameController] GET /games/{} - Retrieving game", gameId);
        return ResponseEntity.ok(ApiResponseDto.ok("Game retrieved", gameFacade.findById(gameId)));
    }

    @Operation(summary = "Get all games or filter by league and season", tags = {"Game Retrieval"})
    @ApiResponse(responseCode = "200", description = "Games retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GameDetailResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<GameDetailResponseDto>>> getGames(
            @Parameter(description = "Optional League ID") @RequestParam(required = false) Long leagueId,
            @Parameter(description = "Optional Season year") @RequestParam(required = false) Integer seasonYear) {

        if (leagueId != null && seasonYear != null) {
            log.info("[GameController] GET /games?leagueId={}&seasonYear={} - Filtered fetch", leagueId, seasonYear);
            return ResponseEntity.ok(ApiResponseDto.ok("Filtered games retrieved",
                    gameFacade.findGameSummariesByLeagueAndSeason(leagueId, seasonYear)));
        }

        log.info("[GameController] GET /games - Fetching all games");
        return ResponseEntity.ok(ApiResponseDto.ok("All games retrieved",
                gameFacade.findAllSummaries()));
    }

    @Operation(summary = "Schedule a new match", tags = {"Game Management"})
    @ApiResponse(responseCode = "201", description = "Match scheduled",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping
    public ResponseEntity<ApiResponseDto<GameDetailResponseDto>> scheduleMatch(
            @Valid @RequestBody ScheduleMatchRequestDto request) {
        log.info("[GameController] POST /games - Scheduling new match");
        GameDetailResponseDto match = gameFacade.scheduleMatch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.created("Match scheduled", match));
    }

    @Operation(summary = "Update match result", tags = {"Game Management"})
    @ApiResponse(responseCode = "200", description = "Game result updated",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PutMapping("/{gameId}/result")
    public ResponseEntity<ApiResponseDto<GameDetailResponseDto>> updateGameResult(
            @Parameter(description = "Game ID") @PathVariable Long gameId,
            @Valid @RequestBody UpdateResultRequestDto dto) {
        log.info("[GameController] PUT /games/{}/result - Updating game result", gameId);
        GameDetailResponseDto updatedGame = gameFacade.updateGameResult(gameId, dto);
        return ResponseEntity.ok(ApiResponseDto.ok("Game result updated", updatedGame));
    }

    @Operation(summary = "Delete a game", tags = {"Game Management"})
    @ApiResponse(responseCode = "204", description = "Game deleted")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> deleteGame(
            @Parameter(description = "Game ID") @PathVariable Long gameId) {
        log.info("[GameController] DELETE /games/{} - Deleting game", gameId);
        gameFacade.delete(gameId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get match history of a team along with planned matches", tags = {"Game History"})
    @ApiResponse(responseCode = "200", description = "Team match history retrieved",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/history")
    public ResponseEntity<ApiResponseDto<List<GameDetailResponseDto>>> getMatchHistory(
            @Parameter(description = "Team ID") @RequestParam Long teamId) {
        log.info("[GameController] GET /games/history?teamId={} - Retrieving match history", teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Team match history retrieved", gameFacade.findGameHistoryByTeamId(teamId)));
    }

    @Operation(summary = "Generate schedule for a season", tags = {"Schedule Management"})
    @ApiResponse(responseCode = "201", description = "Schedule generated",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GameDetailResponseDto.class))))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/schedules")
    public ResponseEntity<ApiResponseDto<ScheduleResponseDto>> generateSchedule(
            @Valid @RequestBody ScheduleRequestDto request) {
        log.info("[GameController] POST /games/schedules - Generating schedule");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.created("Schedule generated", gameFacade.generateSchedule(request)));
    }

    @Operation(summary = "Simulate a match by match ID", tags = {"Game Simulation"})
    @ApiResponse(responseCode = "200", description = "Match simulated",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/{matchId}/simulation")
    public ResponseEntity<ApiResponseDto<GameDetailResponseDto>> simulateMatch(
            @Parameter(description = "Match ID") @PathVariable Long matchId) {
        log.info("[GameController] POST /games/{}/simulation - Simulating match", matchId);
        GameDetailResponseDto result = gameFacade.simulateMatch(matchId);
        return ResponseEntity.ok(ApiResponseDto.ok("Match simulated", result));
    }

    @Operation(summary = "Retrieve upcoming matches", tags = {"Upcoming Matches"})
    @ApiResponse(responseCode = "200", description = "Upcoming matches retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GameDetailResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/upcoming")
    public ResponseEntity<ApiResponseDto<List<GameDetailResponseDto>>> getUpcomingMatches(
            @Valid @RequestBody RetrieveUpcomingMatchesRequestDto dto) {
        log.info("[GameController] POST /games/upcoming - Retrieving upcoming matches: {}", dto);

        List<GameDetailResponseDto> matches = (dto.getTeamId() != null)
                ? gameFacade.getUpcomingMatchesForTeam(dto)
                : gameFacade.getUpcomingMatchesForLeague(dto);

        return ResponseEntity.ok(ApiResponseDto.ok("Upcoming matches retrieved", matches));
    }
}