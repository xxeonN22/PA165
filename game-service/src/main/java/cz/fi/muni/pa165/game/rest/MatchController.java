package cz.fi.muni.pa165.game.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.gameService.*;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.game.facade.MatchFacade;
import cz.fi.muni.pa165.game.integration.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/matches")
@RequiredArgsConstructor
@Tag(name = "matches", description = "Match API")
public class MatchController {

    private final MatchFacade matchFacade;
    private final TeamService teamService;


    @GetMapping("/test")
    public ResponseEntity<List<TeamSimpleResponseDto>> test() {
        return ResponseEntity.ok(teamService.getTeamsByLeague(UUID.randomUUID()));
    }

    @Operation(summary = "Schedule a new match")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Match scheduled successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "League or teams not found")
    })
    @PostMapping
    public ResponseEntity<ApiResponseDto<MatchDto>> scheduleMatch(@Valid @RequestBody ScheduleMatchRequestDto request) {
        MatchDto match = matchFacade.scheduleMatch(request);
        return ResponseEntity.created(URI.create("/matches/" + match.getId()))
                .body(ApiResponseDto.<MatchDto>builder()
                        .message("Match scheduled successfully")
                        .data(match)
                        .timestamp(OffsetDateTime.now())
                        .build());
    }

    @Operation(summary = "Get match details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Match details retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Match not found")
    })
    @PostMapping("/{id}")
    public ResponseEntity<ApiResponseDto<MatchWithResultDto>> getMatchDetails(@PathVariable("id") UUID matchId) {
        MatchWithResultDto match = matchFacade.getMatchDetails(matchId);
        return ResponseEntity.ok(ApiResponseDto.<MatchWithResultDto>builder()
                .message("Match details retrieved successfully")
                .data(match)
                .timestamp(OffsetDateTime.now())
                .build());
    }

    @Operation(summary = "Get match history for a team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Match history retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @GetMapping("/teams/{teamId}/history")
    public ResponseEntity<ApiResponseDto<List<MatchWithResultDto>>> getMatchHistoryForTeam(@PathVariable("teamId") UUID teamId) {
        List<MatchWithResultDto> matchHistory = matchFacade.getMatchHistoryForTeam(teamId);
        return ResponseEntity.ok(ApiResponseDto.<List<MatchWithResultDto>>builder()
                .message("Match history retrieved successfully")
                .data(matchHistory)
                .timestamp(OffsetDateTime.now())
                .build());
    }

    @Operation(summary = "Get upcoming matches for a team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Upcoming matches retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @GetMapping("/teams/{teamId}/upcoming")
    public ResponseEntity<ApiResponseDto<List<MatchDto>>> getUpcomingMatchesForTeam(@PathVariable("teamId") UUID teamId) {
        List<MatchDto> upcomingMatches = matchFacade.getUpcomingMatchesForTeam(teamId);
        return ResponseEntity.ok(ApiResponseDto.<List<MatchDto>>builder()
                .message("Upcoming matches retrieved successfully")
                .data(upcomingMatches)
                .timestamp(OffsetDateTime.now())
                .build());
    }

    @Operation(summary = "Get matches for a league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Matches retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "League not found")
    })
    @GetMapping("/leagues/{leagueId}")
    public ResponseEntity<ApiResponseDto<List<MatchDto>>> getMatchesForLeague(@PathVariable("leagueId") UUID leagueId) {
        List<MatchDto> matches = matchFacade.getMatchesForLeague(leagueId);
        return ResponseEntity.ok(ApiResponseDto.<List<MatchDto>>builder()
                .message("Matches retrieved successfully")
                .data(matches)
                .timestamp(OffsetDateTime.now())
                .build());
    }

    @Operation(summary = "Generate match schedule for a league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Match schedule generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "League not found")
    })
    @PostMapping("/schedule")
    public ResponseEntity<ApiResponseDto<List<MatchDto>>> generateMatchSchedule(@Valid @RequestBody GenerateMatchScheduleRequestDto request) {
        List<MatchDto> matchSchedule = matchFacade.generateMatchSchedule(request);
        return ResponseEntity.ok(ApiResponseDto.<List<MatchDto>>builder()
                .message("Match schedule generated successfully")
                .data(matchSchedule)
                .timestamp(OffsetDateTime.now())
                .build());
    }

    @Operation(summary = "Simulate a match")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Match simulated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Match not found")
    })
    @PostMapping("/simulate")
    public ResponseEntity<ApiResponseDto<MatchResultDto>> simulateMatch(@Valid @RequestBody MatchSimulationRequestDto request) {
        MatchResultDto matchResult = matchFacade.simulateMatch(request);
        return ResponseEntity.ok(ApiResponseDto.<MatchResultDto>builder()
                .message("Match simulated successfully")
                .data(matchResult)
                .timestamp(OffsetDateTime.now())
                .build());
    }
}
