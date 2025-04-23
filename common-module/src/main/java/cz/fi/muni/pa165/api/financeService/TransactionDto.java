package cz.fi.muni.pa165.api.financeService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import cz.fi.muni.pa165.data.enums.TransferType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "TransactionDto", description = "DTO representing a transfer or release of a player")
public class TransactionDto extends ReferenceEntityDto {

    @NotNull(message = "Source team ID is required")
    @Schema(description = "ID of the team sending the funds", example = "1")
    private Long fromTeamId;

    @NotNull(message = "Target team ID is required")
    @Schema(description = "ID of the team receiving the funds", example = "1")
    private Long toTeamId;

    @NotNull(message = "Player ID is required")
    @Schema(description = "ID of the player involved in the transfer", example = "1")
    private Long playerId;

    @NotNull(message = "Transfer amount is required")
    @Schema(description = "Amount of money transferred", example = "250000.0")
    private BigDecimal amount;

    @NotNull(message = "Transfer type is required")
    @Schema(description = "Type of the transfer (e.g., TRANSFER_IN, TRANSFER_OUT)", example = "TRANSFER_IN")
    private TransferType transferType;

    @NotNull(message = "Timestamp is required")
    @Schema(description = "Timestamp of the transaction", example = "2025-04-02T15:30:00")
    private Instant timestamp;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TransactionDto that)) return false;
        return Objects.equals(getFromTeamId(), that.getFromTeamId()) && Objects.equals(getToTeamId(), that.getToTeamId()) && Objects.equals(getPlayerId(), that.getPlayerId()) && Objects.equals(getAmount(), that.getAmount()) && getTransferType() == that.getTransferType();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFromTeamId(), getToTeamId(), getPlayerId(), getAmount(), getTransferType());
    }
}