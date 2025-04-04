package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "PlayerShortDto", description = "Basic player information without team details")
public class PlayerShortDto {

    @Schema(description = "ID of the player", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "First name of the player", example = "Samuel")
    private String firstName;

    @Schema(description = "Last name of the player", example = "Tuka")
    private String lastName;

    @Schema(description = "Market value of the player", example = "500000")
    private Integer marketValue;

    @Schema(description = "Position of the player", example = "FORWARD")
    private PlayerPosition position;

    @Schema(description = "Strength rating of the player", example = "85")
    private Integer strength;
}