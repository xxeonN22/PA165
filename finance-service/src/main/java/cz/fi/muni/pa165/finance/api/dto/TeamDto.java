package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "TeamDto", description = "DTO representing a team's financial data")
public class TeamDto {

    @NotNull(message = "Team ID is required")
    @Schema(description = "ID of the team", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID id;

    @NotNull(message = "Budget amount is required")
    @Schema(description = "Budget of the team", example = "201413.0")
    private float budget;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public float getBudget() {
        return budget;
    }

    public void setBudget(float budget) {
        this.budget = budget;
    }
}