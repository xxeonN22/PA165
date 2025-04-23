package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "UpdateTeamRequestDto", description = "DTO used for updating basic team details")
public class UpdateTeamRequestDto {

    @NotBlank(message = "Team name is required")
    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @NotNull(message = "Team budget is required")
    @Schema(description = "Budget of the team", example = "1200000.0")
    private BigDecimal budget;
}