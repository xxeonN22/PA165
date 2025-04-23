package cz.fi.muni.pa165.api.playerService;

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
@Schema(name = "UpsertPlayerRequestDto", description = "DTO for creating or updating a player")
public class UpsertPlayerRequestDto {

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
    private PlayerPositionDto position;

    @Min(1)
    @Max(100)
    @Schema(description = "Strength (1-100)", example = "88")
    private int strength;

    @Schema(description = "Team ID the player belongs to", example = "1")
    private Long teamId;
}