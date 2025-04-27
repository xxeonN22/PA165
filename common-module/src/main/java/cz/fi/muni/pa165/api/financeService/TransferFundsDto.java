package cz.fi.muni.pa165.api.financeService;

import cz.fi.muni.pa165.data.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TransferFundsDto", description = "DTO for transferring budget between teams")
public class TransferFundsDto {

    @NotNull(message = "Source team ID is required")
    @Schema(description = "Team ID from which funds are taken", example = "1")
    private Long fromTeamId;

    @NotNull(message = "Target team ID is required")
    @Schema(description = "Team ID which receives the funds", example = "2")
    private Long toTeamId;

    @NotNull(message = "Transfer amount is required")
    @Min(value = 0, message = "Amount must be positive")
    @Schema(description = "Amount of money to transfer", example = "90000.0")
    private BigDecimal amount;

    @NotNull(message = "Transaction type is required")
    @Schema(description = "Type of the transaction", example = "TEAM_TRANSFER")
    private TransactionType transactionType;
}