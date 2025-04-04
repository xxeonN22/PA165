package cz.fi.muni.pa165.api.financeService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TransferFundsDto", description = "DTO for transferring budget between teams")
public class TransferFundsDto {

    @NotNull(message = "Source team ID is required")
    @Schema(description = "Team ID from which funds are taken", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID fromTeamId;

    @NotNull(message = "Target team ID is required")
    @Schema(description = "Team ID which receives the funds", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID toTeamId;

    @NotNull(message = "Transfer amount is required")
    @Min(value = 0, message = "Amount must be positive")
    @Schema(description = "Amount of money to transfer", example = "90000.0")
    private Float amount;
}