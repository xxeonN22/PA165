package cz.fi.muni.pa165.api.financeService;

import cz.fi.muni.pa165.data.enums.TransferType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TransactionDto", description = "DTO representing a transfer or release of a player")
public class TransactionDto {

    @NotNull(message = "Transaction ID is required")
    @Schema(description = "ID of the transaction", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID id;

    @NotNull(message = "Source team ID is required")
    @Schema(description = "ID of the team sending the funds", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID fromTeamId;

    @NotNull(message = "Target team ID is required")
    @Schema(description = "ID of the team receiving the funds", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID toTeamId;

    @NotNull(message = "Player ID is required")
    @Schema(description = "ID of the player involved in the transfer", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID playerId;

    @NotNull(message = "Transfer amount is required")
    @Schema(description = "Amount of money transferred", example = "250000.0")
    private Float amount;

    @NotNull(message = "Transfer type is required")
    @Schema(description = "Type of the transfer (e.g., TRANSFER_IN, TRANSFER_OUT)", example = "TRANSFER_IN")
    private TransferType transferType;

    @NotNull(message = "Timestamp is required")
    @Schema(description = "Timestamp of the transaction", example = "2025-04-02T15:30:00")
    private Instant timestamp;
}