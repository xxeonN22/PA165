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
@Schema(name = "UpdateBudgetRequestDto", description = "DTO representing a budget modification request")
public class UpdateBudgetRequestDto {

    @NotNull(message = "Budget amount is required")
    @Schema(description = "Current budget amount", example = "1250000.0")
    private BigDecimal amount;
}