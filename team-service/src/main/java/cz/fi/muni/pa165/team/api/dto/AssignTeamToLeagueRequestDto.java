package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(name = "AssignTeamToLeagueRequestDto", description = "DTO for assigning a team to a league")
public class AssignTeamToLeagueRequestDto {

    @NotNull(message = "Team ID is required")
    @Schema(description = "ID of the team to be assigned", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the target league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID leagueId;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public UUID getLeagueId() {
        return leagueId;
    }

    public void setLeagueId(UUID leagueId) {
        this.leagueId = leagueId;
    }

    @Override
    public String toString() {
        return "AssignTeamToLeagueRequestDto{" +
                "teamId=" + teamId +
                ", leagueId=" + leagueId +
                '}';
    }
}