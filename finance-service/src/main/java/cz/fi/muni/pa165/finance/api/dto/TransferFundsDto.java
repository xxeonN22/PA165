package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Schema(name = "TransferFundsDto", description = "DTO for transferring funds between teams")
public class TransferFundsDto {

    @NotNull(message = "Source team ID is required")
    @Schema(description = "ID of the team sending the money", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID fromTeamId;

    @NotNull(message = "Destination team ID is required")
    @Schema(description = "ID of the team receiving the money", example = "2d5a1cde-5d99-4a87-8321-1a55f2662b0a")
    private UUID toTeamId;

    @NotNull(message = "Transfer amount is required")
    @Schema(description = "Amount being transferred", example = "100000.0")
    private Float transferAmount;

    public UUID getFromTeamId() {
        return fromTeamId;
    }

    public void setFromTeamId(UUID fromTeamId) {
        this.fromTeamId = fromTeamId;
    }

    public UUID getToTeamId() {
        return toTeamId;
    }

    public void setToTeamId(UUID toTeamId) {
        this.toTeamId = toTeamId;
    }

    public Float getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(Float transferAmount) {
        this.transferAmount = transferAmount;
    }
}
