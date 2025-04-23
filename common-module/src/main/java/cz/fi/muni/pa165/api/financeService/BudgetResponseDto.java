package cz.fi.muni.pa165.api.financeService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "BudgetResponseDto", description = "DTO representing a team's budget")
public class BudgetResponseDto {

    @Schema(description = "Budget ID", example = "1")
    private Long budgetId;

    @Schema(description = "Team ID this budget belongs to", example = "1")
    private Long teamId;

    @Schema(description = "Current budget amount", example = "1250000.0")
    private BigDecimal amount;
}