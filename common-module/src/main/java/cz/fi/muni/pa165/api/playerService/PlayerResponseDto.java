package cz.fi.muni.pa165.api.playerService;

import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(of = "id")
@Schema(name = "PlayerResponseDto", description = "DTO representing a player in a team")
public class PlayerResponseDto {

    @Schema(description = "ID of the player", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "Player's first name", example = "Samuel")
    private String firstName;

    @Schema(description = "Player's last name", example = "Tuka")
    private String lastName;

    @Schema(description = "Team the player belongs to (nullable for free agents)")
    private TeamSimpleResponseDto team;

    @Schema(description = "Estimated market value in EUR", example = "500000.0")
    private Float marketValue;

    @Schema(description = "Position of the player on the field", example = "FORWARD")
    private PlayerPosition position;

    @Schema(description = "Player strength from 1 to 100", example = "85")
    private int strength;
}