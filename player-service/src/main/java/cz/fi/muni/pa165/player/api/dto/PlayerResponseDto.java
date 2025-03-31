package cz.fi.muni.pa165.player.api.dto;

import cz.fi.muni.pa165.api.teamService.TeamDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Schema(name = "PlayerResponseDto", description = "Player Data Transfer Object")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerResponseDto {
    @Schema(description = "ID of the player", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "First name of the player", example = "Connor")
    private String firstName;

    @Schema(description = "Last name of the player", example = "McDavid")
    private String lastName;

    @Schema(description = "Team to which the player belongs")
    private TeamDto team;

    @Schema(description = "Market value of the player in millions", example = "9.5")
    private float marketValue;

    @Schema(description = "Position of the player")
    private PlayerPositionDto position;

    @Schema(description = "Player strength (1-100)", example = "88")
    private int strength;
}