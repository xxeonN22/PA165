package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "AddFundsDto", description = "DTO for adding funds when selling a player")
public class AddFundsDto {

    @NotNull(message = "Budget ID is required")
    @Schema(description = "ID of the budget selling the player", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID budgetId;

    @NotNull(message = "Sale price is required")
    @Schema(description = "Price of the player being sold", example = "70000.0")
    private BigDecimal saleAmount;

    public UUID getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(UUID budgetId) {
        this.budgetId = budgetId;
    }

    public BigDecimal getSaleAmount() {
        return saleAmount;
    }

    public void setSaleAmount(BigDecimal saleAmount) {
        this.saleAmount = saleAmount;
    }
}
