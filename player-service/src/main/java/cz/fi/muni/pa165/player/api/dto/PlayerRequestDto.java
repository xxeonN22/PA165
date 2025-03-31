package cz.fi.muni.pa165.player.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "PlayerRequestDto", description = "DTO for creating or updating a player")
public class PlayerRequestDto {

    @NotBlank
    @Schema(description = "First name", example = "Connor")
    private String firstName;

    @NotBlank
    @Schema(description = "Last name", example = "McDavid")
    private String lastName;

    @PositiveOrZero
    @Schema(description = "Market value in millions", example = "9.5")
    private float marketValue;

    @NotNull
    @Schema(description = "Player position")
    private PlayerPositionDto position;

    @Min(1)
    @Max(100)
    @Schema(description = "Strength (1-100)", example = "88")
    private int strength;

    @Schema(description = "Team ID", example = "42")
    private Long teamId;
}