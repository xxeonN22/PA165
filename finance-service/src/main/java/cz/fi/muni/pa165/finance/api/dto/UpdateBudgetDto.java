package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "UpdateBudgetDto", description = "DTO for updating a budget's budget")
public class UpdateBudgetDto {

    @NotNull(message = "Budget ID is required")
    @Schema(description = "ID of the budget", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID budgetId;

    @NotNull(message = "New budget amount is required")
    @Schema(description = "New budget for the budget", example = "500000.0")
    private BigDecimal newBudget;

    public UUID getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(UUID budgetId) {
        this.budgetId = budgetId;
    }

    public BigDecimal getNewBudget() {
        return newBudget;
    }

    public void setNewBudget(BigDecimal newBudget) {
        this.newBudget = newBudget;
    }
}
