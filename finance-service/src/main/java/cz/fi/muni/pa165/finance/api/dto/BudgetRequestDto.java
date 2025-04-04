package cz.fi.muni.pa165.finance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "BudgetDto", description = "DTO representing a team's budget")
public class BudgetRequestDto {

    @NotNull(message = "Associated team ID is required")
    @Schema(description = "Team ID this budget belongs to", example = "a1b2c3d4-e5f6-7890-abcd-1234567890ef")
    private UUID teamId;

    @NotNull(message = "Budget amount is required")
    @Schema(description = "Current budget amount", example = "1250000.0")
    private Float amount;
}