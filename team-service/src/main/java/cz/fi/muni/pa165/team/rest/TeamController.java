package cz.fi.muni.pa165.team.rest;

import cz.fi.muni.pa165.team.api.dto.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.team.api.dto.TeamDto;
import cz.fi.muni.pa165.team.api.dto.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.team.api.dto.TeamSimpleResponseDto;
import cz.fi.muni.pa165.team.facade.TeamFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/teams")
@Tag(name = "Team API", description = "Operations related to team, league, player, and manager management")
public class TeamController {

    private static final Logger log = LoggerFactory.getLogger(TeamController.class);
    private final TeamFacade teamFacade;

    public TeamController(TeamFacade teamFacade) {
        this.teamFacade = teamFacade;
    }

    @Operation(summary = "Create a new team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Team successfully created"),
            @ApiResponse(responseCode = "409", description = "Team with the given name already exists in the league"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PostMapping
    public ResponseEntity<TeamDto> createTeam(@Valid @RequestBody TeamDto dto) {
        log.info("[TeamController] Creating team: {}", dto.getName());
        TeamDto created = teamFacade.createTeam(dto);
        log.info("[TeamController] Team created with ID: {}", created.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update existing team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team successfully updated"),
            @ApiResponse(responseCode = "404", description = "Team not found"),
            @ApiResponse(responseCode = "409", description = "Another team with the same name exists in the league"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PutMapping("/{teamId}")
    public ResponseEntity<TeamDto> updateTeam(@Parameter(description = "ID of the team to be updated") @PathVariable UUID teamId,
                                              @Valid @RequestBody TeamDto dto) {
        log.info("[TeamController] Updating team with ID: {}", teamId);
        TeamDto updated = teamFacade.updateTeam(teamId, dto);
        log.info("[TeamController] Team updated: {}", updated);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Get team by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team found"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @GetMapping("/{teamId}")
    public ResponseEntity<TeamDto> getTeamById(@Parameter(description = "ID of the team") @PathVariable UUID teamId) {
        log.info("[TeamController] Getting team by ID: {}", teamId);
        TeamDto team = teamFacade.findById(teamId);
        log.debug("[TeamController] Found team: {}", team);
        return ResponseEntity.ok(team);
    }

    @Operation(summary = "Delete team by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Team successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> deleteTeam(@Parameter(description = "ID of the team to be deleted") @PathVariable UUID teamId) {
        log.info("[TeamController] Deleting team with ID: {}", teamId);
        teamFacade.deleteTeam(teamId);
        log.info("[TeamController] Team with ID {} deleted", teamId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get all teams")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Teams retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<TeamSimpleResponseDto>> getAllTeams() {
        log.info("[TeamController] Retrieving all teams");
        return ResponseEntity.ok(teamFacade.findAll());
    }

    @Operation(summary = "Get available (unassigned) teams")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Teams retrieved successfully")
    })
    @GetMapping("/available")
    public ResponseEntity<List<TeamSimpleResponseDto>> getAvailableTeams() {
        log.info("[TeamController] Retrieving available teams");
        return ResponseEntity.ok(teamFacade.findAvailableTeams());
    }

    @Operation(summary = "Get teams by league ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Teams retrieved successfully")
    })
    @GetMapping("/league/{leagueId}")
    public ResponseEntity<List<TeamSimpleResponseDto>> getTeamsByLeague(@Parameter(description = "ID of the league") @PathVariable UUID leagueId) {
        log.info("[TeamController] Getting teams in league {}", leagueId);
        return ResponseEntity.ok(teamFacade.findByLeagueId(leagueId));
    }

    @Operation(summary = "Get player IDs from team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of player IDs retrieved"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @GetMapping("/{teamId}/players/ids")
    public ResponseEntity<List<UUID>> getPlayerIds(@Parameter(description = "ID of the team") @PathVariable UUID teamId) {
        log.info("[TeamController] Getting player IDs for team {}", teamId);
        return ResponseEntity.ok(teamFacade.getPlayerIdsFromTeam(teamId));
    }

    @Operation(summary = "Get full player roster with stats")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team stats retrieved"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @GetMapping("/{teamId}/players/stats")
    public ResponseEntity<TeamPlayersStatsResponseDto> getTeamRosterStats(@Parameter(description = "ID of the team") @PathVariable UUID teamId) {
        log.info("[TeamController] Getting roster stats for team {}", teamId);
        return ResponseEntity.ok(teamFacade.getTeamRosterWithStats(teamId));
    }

    @Operation(summary = "Assign player to team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Player successfully assigned to the team"),
            @ApiResponse(responseCode = "404", description = "Team or Player not found"),
            @ApiResponse(responseCode = "409", description = "Player already assigned to a team")
    })
    @PostMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<Void> assignPlayer(@Parameter(description = "ID of the team") @PathVariable UUID teamId,
                                             @Parameter(description = "ID of the player") @PathVariable UUID playerId) {
        log.info("[TeamController] Assigning player {} to team {}", playerId, teamId);
        teamFacade.assignPlayer(teamId, playerId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Remove player from team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Player successfully removed from the team"),
            @ApiResponse(responseCode = "404", description = "Team or Player not found"),
            @ApiResponse(responseCode = "409", description = "Player is not part of the team")
    })
    @DeleteMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<Void> removePlayer(@Parameter(description = "ID of the team") @PathVariable UUID teamId,
                                             @Parameter(description = "ID of the player") @PathVariable UUID playerId) {
        log.info("[TeamController] Removing player {} from team {}", playerId, teamId);
        teamFacade.removePlayer(teamId, playerId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Transfer player between teams")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Player successfully transferred"),
            @ApiResponse(responseCode = "404", description = "Team or Player not found"),
            @ApiResponse(responseCode = "409", description = "Invalid transfer operation")
    })
    @PostMapping("/transfer")
    public ResponseEntity<Void> transferPlayer(@Parameter(description = "ID of the team the player comes from") @RequestParam UUID fromTeamId,
                                               @Parameter(description = "ID of the team the player goes to") @RequestParam UUID toTeamId,
                                               @Parameter(description = "ID of the player") @RequestParam UUID playerId) {
        log.info("[TeamController] Transferring player {} from team {} to team {}", playerId, fromTeamId, toTeamId);
        teamFacade.transferPlayer(fromTeamId, toTeamId, playerId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Assign manager to team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Manager successfully assigned to the team"),
            @ApiResponse(responseCode = "404", description = "Team or Manager not found"),
            @ApiResponse(responseCode = "409", description = "Manager or team already assigned")
    })
    @PostMapping("/{teamId}/manager/{managerId}")
    public ResponseEntity<Void> assignManager(@Parameter(description = "ID of the team") @PathVariable UUID teamId,
                                              @Parameter(description = "ID of the manager") @PathVariable UUID managerId) {
        log.info("[TeamController] Assigning manager {} to team {}", managerId, teamId);
        teamFacade.assignManager(teamId, managerId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Remove manager from team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Manager successfully removed"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    @DeleteMapping("/{teamId}/manager")
    public ResponseEntity<Void> removeManager(@Parameter(description = "ID of the team") @PathVariable UUID teamId) {
        log.info("[TeamController] Removing manager from team {}", teamId);
        teamFacade.removeManager(teamId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Create a new league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "League successfully created"),
            @ApiResponse(responseCode = "409", description = "League with the given name already exists"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PostMapping("/leagues")
    public ResponseEntity<EuropeChampionsLeagueDto> createLeague(@Valid @RequestBody EuropeChampionsLeagueDto dto) {
        log.info("[TeamController] Creating league {}", dto.getName());
        EuropeChampionsLeagueDto created = teamFacade.createLeague(dto);
        log.info("[TeamController] League created with ID: {}", created.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update existing league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League successfully updated"),
            @ApiResponse(responseCode = "404", description = "League not found"),
            @ApiResponse(responseCode = "409", description = "Another league with the same name exists"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PutMapping("/leagues/{leagueId}")
    public ResponseEntity<EuropeChampionsLeagueDto> updateLeague(@Parameter(description = "ID of the league") @PathVariable UUID leagueId,
                                                                 @Valid @RequestBody EuropeChampionsLeagueDto dto) {
        log.info("[TeamController] Updating league {}", leagueId);
        EuropeChampionsLeagueDto updated = teamFacade.updateLeague(leagueId, dto);
        log.info("[TeamController] League updated: {}", updated);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete league by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "League successfully deleted"),
            @ApiResponse(responseCode = "404", description = "League not found")
    })
    @DeleteMapping("/leagues/{leagueId}")
    public ResponseEntity<Void> deleteLeague(@Parameter(description = "ID of the league") @PathVariable UUID leagueId) {
        log.info("[TeamController] Deleting league {}", leagueId);
        teamFacade.deleteLeague(leagueId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get all leagues")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Leagues retrieved successfully")
    })
    @GetMapping("/leagues")
    public ResponseEntity<List<EuropeChampionsLeagueDto>> getAllLeagues() {
        log.info("[TeamController] Getting all leagues");
        List<EuropeChampionsLeagueDto> leagues = teamFacade.findAllLeagues();
        log.debug("[TeamController] Leagues retrieved: {}", leagues.size());
        return ResponseEntity.ok(leagues);
    }

    @Operation(summary = "Get league by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League found"),
            @ApiResponse(responseCode = "404", description = "League not found")
    })
    @GetMapping("/leagues/{leagueId}")
    public ResponseEntity<EuropeChampionsLeagueDto> getLeagueById(@Parameter(description = "ID of the league") @PathVariable UUID leagueId) {
        log.info("[TeamController] Retrieving league with ID: {}", leagueId);
        EuropeChampionsLeagueDto league = teamFacade.findLeagueById(leagueId);
        log.debug("[TeamController] League retrieved: {}", league);
        return ResponseEntity.ok(league);
    }

    @Operation(summary = "Assign team to league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Team assigned to league"),
            @ApiResponse(responseCode = "404", description = "Team or League not found")
    })
    @PostMapping("/{teamId}/league/{leagueId}")
    public ResponseEntity<Void> assignTeamToLeague(@Parameter(description = "ID of the team") @PathVariable UUID teamId,
                                                   @Parameter(description = "ID of the league") @PathVariable UUID leagueId) {
        log.info("[TeamController] Assigning team {} to league {}", teamId, leagueId);
        teamFacade.assignTeamToLeague(teamId, leagueId);
        log.info("[TeamController] Team {} assigned to league {}", teamId, leagueId);
        return ResponseEntity.ok().build();
    }
}