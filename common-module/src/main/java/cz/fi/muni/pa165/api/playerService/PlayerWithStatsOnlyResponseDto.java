package cz.fi.muni.pa165.api.playerService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "PlayerWithStatsOnlyResponseDto", description = "DTO containing only player's ID and strength")
public class PlayerWithStatsOnlyResponseDto extends ReferenceEntityDto {

    @Schema(description = "Strength value between 1 and 100", example = "85")
    private int strength;
}