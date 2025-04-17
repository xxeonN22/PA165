package cz.fi.muni.pa165.api.financeService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "BudgetDto", description = "DTO representing a team's budget")
public class BudgetRequestDto {

    @NotNull(message = "Associated team ID is required")
    @Schema(description = "Team ID this budget belongs to", example = "1")
    private Long teamId;

    @NotNull(message = "Budget amount is required")
    @Schema(description = "Current budget amount", example = "1250000.0")
    private BigDecimal amount;
}