package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(name = "AssignManagerTeamRequestDto", description = "DTO for assigning a manager to a team")
public class AssignManagerTeamRequestDto {

    @NotNull(message = "Team ID is required")
    @Schema(description = "ID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;

    @NotNull(message = "Manager ID is required")
    @Schema(description = "ID of the manager", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID managerId;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public UUID getManagerId() {
        return managerId;
    }

    public void setManagerId(UUID managerId) {
        this.managerId = managerId;
    }

    @Override
    public String toString() {
        return "AssignManagerTeamRequestDto{" +
                "teamId=" + teamId +
                ", managerId=" + managerId +
                '}';
    }
}