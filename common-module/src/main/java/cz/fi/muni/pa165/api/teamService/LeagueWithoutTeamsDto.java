package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "LeagueShortDto", description = "Basic information about the league")
public class LeagueWithoutTeamsDto {

    @Schema(description = "ID of the league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "Name of the league", example = "NHL")
    private String name;

    @Schema(description = "Country of the league", example = "United States of America")
    private String country;
}