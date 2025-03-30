package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Schema(name = "DeductFundsDto", description = "DTO for deducting funds when buying a player")
public class DeductFundsDto {

    @NotNull(message = "Team ID is required")
    @Schema(description = "ID of the team buying the player", example = "3f5a1bde-4d99-4f47-9321-3c55f2262e0a")
    private UUID teamId;

    @NotNull(message = "Player price is required")
    @Schema(description = "Cost of the player being purchased", example = "50000.0")
    private Float playerPrice;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public Float getPlayerPrice() {
        return playerPrice;
    }

    public void setPlayerPrice(Float playerPrice) {
        this.playerPrice = playerPrice;
    }
}
