package cz.fi.muni.pa165.api.financeService;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.data.enums.TransferType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Schema(name = "TransactionDto", description = "DTO representing a transfer or release of a player")
public class TransactionDto {

    @NotNull(message = "Transaction ID is required")
    @Schema(description = "ID of the transaction", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Valid
    @NotNull(message = "Player is required")
    @Schema(description = "Player involved in the transaction")
    private PlayerResponseDto player;

    @Valid
    @NotNull(message = "From team is required")
    @Schema(description = "Team the player is leaving")
    private TeamDto fromTeam;

    @Valid
    @Schema(description = "Team the player is joining (nullable if player is released)")
    private TeamDto toTeam;

    @NotNull(message = "Transfer amount is required")
    @PositiveOrZero(message = "Amount must be zero or positive")
    @Schema(description = "Amount paid for the transfer", example = "50000.0")
    private Float amount;

    @NotNull(message = "Transfer type is required")
    @Schema(description = "Type of transfer (IN or OUT)", example = "TRANSFER_OUT")
    private TransferType transferType;

    @Override
    public String toString() {
        return "TransactionDto{" +
                "player=" + player +
                ", fromTeam=" + (fromTeam != null ? fromTeam.getName() : "null") +
                ", toTeam=" + (toTeam != null ? toTeam.getName() : "null") +
                ", amount=" + amount +
                ", transferType=" + transferType +
                '}';
    }
}