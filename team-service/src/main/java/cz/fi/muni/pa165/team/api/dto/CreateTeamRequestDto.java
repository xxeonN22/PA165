package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "CreateTeamRequestDto", description = "DTO used for creating a new team with optional league")
public class CreateTeamRequestDto {

    @NotBlank(message = "Team name is required")
    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @NotNull(message = "Initial budget amount is required")
    @Positive(message = "Budget must be a positive number")
    @Schema(description = "Initial budget amount for the team", example = "1200000.00")
    private BigDecimal initialBudgetAmount;

    @Schema(description = "ID of the league the team belongs to (nullable)", example = "1")
    private Long leagueId;
}