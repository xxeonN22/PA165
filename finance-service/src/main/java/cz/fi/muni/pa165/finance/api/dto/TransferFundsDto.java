package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "TransferFundsDto", description = "DTO for transferring funds between budgets")
public class TransferFundsDto {

    @NotNull(message = "Source budget ID is required")
    @Schema(description = "ID of the budget sending the money", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID fromBudgetId;

    @NotNull(message = "Destination budget ID is required")
    @Schema(description = "ID of the budget receiving the money", example = "2d5a1cde-5d99-4a87-8321-1a55f2662b0a")
    private UUID toBudgetId;

    @NotNull(message = "Transfer amount is required")
    @Schema(description = "Amount being transferred", example = "100000.0")
    private BigDecimal transferAmount;

    public UUID getFromBudgetId() {
        return fromBudgetId;
    }

    public void setFromBudgetId(UUID fromBudgetId) {
        this.fromBudgetId = fromBudgetId;
    }

    public UUID getToBudgetId() {
        return toBudgetId;
    }

    public void setToBudgetId(UUID toBudgetId) {
        this.toBudgetId = toBudgetId;
    }

    public BigDecimal getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(BigDecimal transferAmount) {
        this.transferAmount = transferAmount;
    }
}
