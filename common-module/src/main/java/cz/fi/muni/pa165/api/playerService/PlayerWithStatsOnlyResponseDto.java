package cz.fi.muni.pa165.api.playerService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "PlayerWithStatsOnlyResponseDto", description = "DTO containing only player's ID and strength")
public class PlayerWithStatsOnlyResponseDto {

    @Schema(description = "ID of the player", example = "1")
    private Long id;

    @Schema(description = "Strength value between 1 and 100", example = "85")
    private int strength;
}