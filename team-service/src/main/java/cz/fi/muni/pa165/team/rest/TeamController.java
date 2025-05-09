package cz.fi.muni.pa165.team.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.openapi.ApiDeleteResponses;
import cz.fi.muni.pa165.api.openapi.ApiModificationResponses;
import cz.fi.muni.pa165.api.openapi.ApiReadOnlyStandardResponses;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.TransferPlayerRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.config.OpenApiConfig;
import cz.fi.muni.pa165.team.facade.TeamFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping(path = "/teams", produces = MediaType.APPLICATION_JSON_VALUE)
public class TeamController {

    private final TeamFacade teamFacade;

    public TeamController(TeamFacade teamFacade) {
        this.teamFacade = teamFacade;
    }

    @Operation(summary = "Create a new team", tags = {"Team Management"})
    @ApiResponse(responseCode = "201", description = "Team successfully created",
            content = @Content(schema = @Schema(implementation = BaseTeamDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping
    public ResponseEntity<ApiResponseDto<BaseTeamDto>> createTeam(@Valid @RequestBody CreateTeamRequestDto dto) {
        log.info("[TeamController] Creating team: {}", dto.getName());
        BaseTeamDto created = teamFacade.createTeam(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("Team created", created));
    }

    @Operation(summary = "Update existing team", tags = {"Team Management"})
    @ApiResponse(responseCode = "200", description = "Team successfully updated",
            content = @Content(schema = @Schema(implementation = TeamDto.class)))
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PreAuthorize("@teamSecurity.isOwner(#teamId)")
    @PutMapping("/{teamId}")
    public ResponseEntity<ApiResponseDto<BaseTeamDto>> updateTeam(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId,
            @Valid @RequestBody UpdateTeamRequestDto dto) {
        log.info("[TeamController] Updating team with ID: {}", teamId);
        BaseTeamDto updated = teamFacade.updateTeam(teamId, dto);
        return ResponseEntity.ok(ApiResponseDto.ok("Team updated", updated));
    }

    @Operation(summary = "Soft delete a team by ID", description = "Marks the team as deleted by setting deletedAt. Does not remove from DB.", tags = {"Team Management"})
    @ApiResponse(responseCode = "204", description = "Team successfully deleted")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> deleteTeam(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {
        log.info("[TeamController] DELETE /teams/{} - Deleting team", teamId);
        teamFacade.deleteTeam(teamId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get team by ID", tags = {"Team Retrieval"})
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Team found",
                    content = @Content(schema = @Schema(implementation = TeamDetailResponseDto.class)))
    })
    @ApiReadOnlyStandardResponses
    @GetMapping("/{teamId}")
    public ResponseEntity<ApiResponseDto<TeamDetailResponseDto>> getTeamById(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {
        log.info("[TeamController] Getting team by ID: {}", teamId);
        TeamDetailResponseDto team = teamFacade.findById(teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Team retrieved", team));
    }

    @Operation(summary = "Get simple team info by ID", tags = {"Team Retrieval"})
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Simple team found",
                    content = @Content(schema = @Schema(implementation = TeamSimpleResponseDto.class)))
    })
    @ApiReadOnlyStandardResponses
    @GetMapping("/{teamId}/simple")
    public ResponseEntity<ApiResponseDto<TeamSimpleResponseDto>> getSimpleTeamById(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {

        log.info("[TeamController] Getting simple team info by ID: {}", teamId);

        TeamSimpleResponseDto team = teamFacade.findSimpleById(teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Simple team retrieved", team));
    }

    @Operation(summary = "Get all teams", tags = {"Team Retrieval"})
    @ApiResponse(responseCode = "200", description = "Teams retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamWithLeagueAndManagerDto.class)))
    )
    @ApiReadOnlyStandardResponses
    @GetMapping
    public ResponseEntity<ApiResponseDto<List<TeamWithLeagueAndManagerDto>>> getAllTeams() {
        log.info("[TeamController] Getting all teams");
        return ResponseEntity.ok(ApiResponseDto.ok("Teams retrieved", teamFacade.findAll()));
    }

    @Operation(summary = "Get available (unassigned) teams", tags = {"Team Retrieval"})
    @ApiResponse(responseCode = "200", description = "Available teams retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamWithLeagueAndManagerDto.class)))
    )
    @ApiReadOnlyStandardResponses
    @GetMapping("/available")
    public ResponseEntity<ApiResponseDto<List<TeamWithLeagueAndManagerDto>>> getAvailableTeams() {
        log.info("[TeamController] Getting available teams");
        return ResponseEntity.ok(ApiResponseDto.ok("Available teams retrieved", teamFacade.findAvailableTeams()));
    }

    @Operation(summary = "Get multiple teams by IDs", tags = {"Team Retrieval"})
    @ApiResponse(responseCode = "200", description = "Teams retrieved")
    @ApiReadOnlyStandardResponses
    @GetMapping("/by-ids")
    public ResponseEntity<ApiResponseDto<List<TeamSimpleResponseDto>>> getTeamsByIds(
            @RequestParam List<Long> ids) {

        log.info("[TeamController] Getting simple teams for IDs: {}", ids);

        List<TeamSimpleResponseDto> teams = teamFacade.findSimplesByIds(ids);
        return ResponseEntity.ok(ApiResponseDto.ok("Teams retrieved", teams));
    }

    @Operation(summary = "Get teams by league ID", tags = {"Team Retrieval"})
    @ApiResponse(responseCode = "200", description = "Teams by league retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamWithLeagueAndManagerDto.class)))
    )
    @ApiReadOnlyStandardResponses
    @GetMapping("/league/{leagueId}")
    public ResponseEntity<ApiResponseDto<List<TeamWithLeagueAndManagerDto>>> getTeamsByLeague(
            @Parameter(description = "League ID", required = true) @PathVariable Long leagueId) {
        log.info("[TeamController] Getting teams in league {}", leagueId);
        return ResponseEntity.ok(ApiResponseDto.ok("Teams by league retrieved", teamFacade.findByLeagueId(leagueId)));
    }

    @Operation(summary = "Get player IDs from team", tags = {"Team Players"})
    @ApiResponse(responseCode = "200", description = "Player IDs retrieved",
            content = @Content(schema = @Schema(implementation = TeamPlayersStatsResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{teamId}/players/ids")
    public ResponseEntity<ApiResponseDto<List<Long>>> getPlayerIds(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {
        log.info("[TeamController] Getting player IDs from team {}", teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Player IDs retrieved", teamFacade.getPlayerIdsFromTeam(teamId)));
    }

    @Operation(summary = "Get full player roster with stats", tags = {"Team Players"})
    @ApiResponse(responseCode = "200", description = "Player stats retrieved",
            content = @Content(schema = @Schema(implementation = TeamPlayersStatsResponseDto.class)))
    @ApiReadOnlyStandardResponses
    @GetMapping("/{teamId}/players/stats")
    public ResponseEntity<ApiResponseDto<TeamPlayersStatsResponseDto>> getRosterWithStats(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {
        log.info("[TeamController] Getting player stats for team {}", teamId);
        return ResponseEntity.ok(ApiResponseDto.ok("Player stats retrieved", teamFacade.getTeamRosterWithStats(teamId)));
    }

    @Operation(summary = "Assign player to team", tags = {"Team Players"})
    @ApiResponse(responseCode = "204", description = "Player assigned successfully")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PreAuthorize("@teamSecurity.isOwner(#teamId)")
    @PostMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<Void> assignPlayer(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId,
            @Parameter(description = "Player ID", required = true) @PathVariable Long playerId) {

        log.info("[TeamController] Assigning player {} to team {}", playerId, teamId);
        teamFacade.assignPlayer(teamId, playerId);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove player from team", tags = {"Team Players"})
    @ApiResponse(responseCode = "204", description = "Player removed")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<Void> removePlayer(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId,
            @Parameter(description = "Player ID", required = true) @PathVariable Long playerId) {
        log.info("[TeamController] Removing player {} from team {}", playerId, teamId);
        teamFacade.removePlayer(teamId, playerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Transfer player between teams", tags = {"Team Players"})
    @ApiResponse(responseCode = "204", description = "Player transferred successfully")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PreAuthorize("@teamSecurity.isOwner(#dto.fromTeamId) and @teamSecurity.isOwner(#dto.toTeamId)")
    @PostMapping("/transfers")
    public ResponseEntity<Void> transferPlayer(
            @Valid @RequestBody TransferPlayerRequestDto dto) {

        log.info("[TeamController] Transferring player {} from team {} to team {}",
                dto.getPlayerId(), dto.getFromTeamId(), dto.getToTeamId());

        teamFacade.transferPlayer(dto.getFromTeamId(), dto.getToTeamId(), dto.getPlayerId());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Assign manager to team", tags = {"Team Managers"})
    @ApiResponse(responseCode = "204", description = "Manager assigned")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/{teamId}/manager/{managerId}")
    public ResponseEntity<Void> assignManager(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId,
            @Parameter(description = "Manager ID", required = true) @PathVariable Long managerId) {
        log.info("[TeamController] Assigning manager {} to team {}", managerId, teamId);
        teamFacade.assignManager(teamId, managerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove manager from team", tags = {"Team Managers"})
    @ApiResponse(responseCode = "204", description = "Manager removed")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/{teamId}/manager")
    public ResponseEntity<Void> removeManager(
            @PathVariable Long teamId) {
        log.info("[TeamController] Removing manager from team {}", teamId);
        teamFacade.removeManager(teamId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Create a new league", tags = {"League Management"})
    @ApiResponse(responseCode = "201", description = "League created")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/leagues")
    public ResponseEntity<ApiResponseDto<LeagueWithoutTeamsDto>> createLeague(
            @Valid @RequestBody UpsertLeagueRequestDto dto) {
        log.info("[TeamController] Creating league {}", dto.getName());
        LeagueWithoutTeamsDto created = teamFacade.createLeague(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok("League created", created));
    }

    @Operation(summary = "Update league", tags = {"League Management"})
    @ApiResponse(responseCode = "200", description = "League updated")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PutMapping("/leagues/{leagueId}")
    public ResponseEntity<ApiResponseDto<LeagueWithoutTeamsDto>> updateLeague(
            @PathVariable Long leagueId,
            @Valid @RequestBody UpsertLeagueRequestDto dto) {
        log.info("[TeamController] Updating league {}", leagueId);
        LeagueWithoutTeamsDto updated = teamFacade.updateLeague(leagueId, dto);
        return ResponseEntity.ok(ApiResponseDto.ok("League updated", updated));
    }

    @Operation(summary = "Soft delete a league", description = "Marks the league as deleted without removing it from the database", tags = {"League Management"})
    @ApiResponse(responseCode = "204", description = "League deleted")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/leagues/{leagueId}")
    public ResponseEntity<Void> deleteLeague(@PathVariable Long leagueId) {
        log.info("[TeamController] Deleting league {}", leagueId);
        teamFacade.deleteLeague(leagueId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get all leagues", tags = {"League Management"})
    @ApiResponse(responseCode = "200", description = "Leagues retrieved",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = LeagueWithoutTeamsDto.class))))
    @ApiReadOnlyStandardResponses
    @GetMapping("/leagues")
    public ResponseEntity<ApiResponseDto<List<LeagueWithoutTeamsDto>>> getAllLeagues() {
        log.info("[TeamController] Getting all leagues");
        return ResponseEntity.ok(ApiResponseDto.ok("Leagues retrieved", teamFacade.findAllLeagues()));
    }

    @Operation(summary = "Get league by ID", tags = {"League Management"})
    @ApiResponse(responseCode = "200", description = "League retrieved")
    @GetMapping("/leagues/{leagueId}")
    public ResponseEntity<ApiResponseDto<EuropeChampionsLeagueDto>> getLeagueById(@PathVariable Long leagueId) {
        log.info("[TeamController] Getting league by ID {}", leagueId);
        return ResponseEntity.ok(ApiResponseDto.ok("League retrieved", teamFacade.findLeagueById(leagueId)));
    }

    @Operation(summary = "Assign team to league", tags = {"League Management"})
    @ApiResponse(responseCode = "204", description = "Team assigned to league")
    @ApiModificationResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_1"})
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_1", "test_2"})
    @PostMapping("/{teamId}/league/{leagueId}")
    public ResponseEntity<ApiResponseDto<Void>> assignTeamToLeague(@Parameter(description = "Team ID", required = true) @PathVariable Long teamId, @Parameter(description = "League ID", required = true) @PathVariable Long leagueId) {
        log.info("[TeamController] Assigning team {} to league {}", teamId, leagueId);
        teamFacade.assignTeamToLeague(teamId, leagueId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove team from league", tags = {"League Management"})
    @ApiResponse(responseCode = "204", description = "Team removed from league")
    @ApiDeleteResponses
    @SecurityRequirement(name = "Bearer", scopes = {"test_2"})
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME, scopes = {"test_2"})
    @DeleteMapping("/{teamId}/league")
    public ResponseEntity<Void> removeTeamFromLeague(
            @Parameter(description = "Team ID", required = true) @PathVariable Long teamId) {

        log.info("[TeamController] Removing team {} from league", teamId);
        teamFacade.removeTeamFromLeague(teamId);
        return ResponseEntity.noContent().build();
    }
}