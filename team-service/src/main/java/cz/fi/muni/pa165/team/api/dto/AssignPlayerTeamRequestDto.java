package cz.fi.muni.pa165.team.api.dto;


import cz.fi.muni.pa165.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "AssignPlayerTeamRequestDto", description = "DTO for assigning team to player")
public class AssignPlayerTeamRequestDto {

    @NotBlank
    @Schema(description = "First name", example = "Connor")
    private String firstName;

    @NotBlank
    @Schema(description = "Last name", example = "McDavid")
    private String lastName;

    @PositiveOrZero
    @Schema(description = "Market value in millions", example = "9.5")
    private BigDecimal marketValue;

    @NotNull
    @Schema(description = "Player position")
    private PlayerPosition position;

    @Min(1)
    @Max(100)
    @Schema(description = "Strength (1-100)", example = "88")
    private int strength;

    @Schema(description = "Team ID", example = "42")
    private Long teamId;
}