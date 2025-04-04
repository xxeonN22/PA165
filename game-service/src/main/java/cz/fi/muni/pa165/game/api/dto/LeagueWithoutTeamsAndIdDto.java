package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(description = "League summary")
public class LeagueWithoutTeamsAndIdDto {

    @Schema(description = "Name of the league", example = "NHL")
    private String name;

    @Schema(description = "Country where the league is based", example = "United States")
    private String country;
}