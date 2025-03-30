package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Schema(name = "UpdateBudgetDto", description = "DTO for updating a team's budget")
public class UpdateBudgetDto {

    @NotNull(message = "Team ID is required")
    @Schema(description = "ID of the team", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID teamId;

    @NotNull(message = "New budget amount is required")
    @Schema(description = "New budget for the team", example = "500000.0")
    private Float newBudget;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public Float getNewBudget() {
        return newBudget;
    }

    public void setNewBudget(Float newBudget) {
        this.newBudget = newBudget;
    }
}
