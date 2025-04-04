package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "BeamDto", description = "DTO representing a budget's financial data")
public class BudgetDto {

    @NotNull(message = "Budget ID is required")
    @Schema(description = "ID of the budget", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID teamId;

    @NotNull(message = "Budget amount is required")
    @Schema(description = "Budget of the budget", example = "201413.0")
    private BigDecimal amount;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID id) {
        this.teamId = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}