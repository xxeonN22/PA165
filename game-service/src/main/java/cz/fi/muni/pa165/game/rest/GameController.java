package cz.fi.muni.pa165.game.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.game.api.dto.*;
import cz.fi.muni.pa165.game.facade.GameFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("/games")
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

    @Operation(summary = "Get all games", tags = {"Game Retrieval"})
    @ApiResponse(responseCode = "200", description = "Games retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GameDetailResponseDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<GameDetailResponseDto>>> getAllGames() {
        log.info("[GameController] GET /games - Retrieving all games");
        return ResponseEntity.ok(ApiResponseDto.ok("Games retrieved", gameFacade.findAllSummaries()));
    }

    @Operation(summary = "Get games by league and season", tags = {"Game Retrieval"})
    @ApiResponse(responseCode = "200", description = "Games retrieved",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/filter")
    public ResponseEntity<ApiResponseDto<List<GameDetailResponseDto>>> getGamesByLeagueAndSeason(
            @Parameter(description = "League ID") @RequestParam Long leagueId,
            @Parameter(description = "Season year") @RequestParam int seasonYear) {
        log.info("[GameController] GET /games/filter?leagueId={}&seasonYear={}", leagueId, seasonYear);
        return ResponseEntity.ok(ApiResponseDto.ok("Games retrieved", gameFacade.findGameSummariesByLeagueAndSeason(leagueId, seasonYear)));
    }

    @Operation(summary = "Schedule a new match", tags = {"Game Management"})
    @ApiResponse(responseCode = "201", description = "Match scheduled",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiModificationResponses
    @PostMapping("/schedule")
    public ResponseEntity<ApiResponseDto<GameDetailResponseDto>> scheduleMatch(
            @Valid @RequestBody ScheduleMatchRequestDto request) {
        log.info("[GameController] POST /games/schedule - Scheduling new match");
        GameDetailResponseDto match = gameFacade.scheduleMatch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.created("Match scheduled", match));
    }

    @Operation(summary = "Update match result", tags = {"Game Management"})
    @ApiResponse(responseCode = "200", description = "Game result updated",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiModificationResponses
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
    @PostMapping("/generate-schedule")
    public ResponseEntity<ApiResponseDto<ScheduleResponseDto>> generateSchedule(
            @Valid @RequestBody ScheduleRequestDto request) {
        log.info("[GameController] POST /games/generate-schedule - Generating schedule");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.created("Schedule generated", gameFacade.generateSchedule(request)));
    }

    @Operation(summary = "Simulate a match by match ID", tags = {"Game Simulation"})
    @ApiResponse(responseCode = "200", description = "Match simulated",
            content = @Content(schema = @Schema(implementation = GameDetailResponseDto.class)))
    @ApiModificationResponses
    @PostMapping("/{matchId}/simulate")
    public ResponseEntity<ApiResponseDto<GameDetailResponseDto>> simulateMatch(
            @Parameter(description = "Match ID") @PathVariable Long matchId) {
        log.info("[GameController] POST /games/{}/simulate - Simulating match", matchId);
        GameDetailResponseDto result = gameFacade.simulateMatch(matchId);
        return ResponseEntity.ok(ApiResponseDto.ok("Match simulated", result));
    }

    @Operation(summary = "Retrieve upcoming matches", tags = {"Upcoming Matches"})
    @ApiResponse(responseCode = "200", description = "Upcoming matches retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GameDetailResponseDto.class))))
    @ApiReadOnlyStandardResponses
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