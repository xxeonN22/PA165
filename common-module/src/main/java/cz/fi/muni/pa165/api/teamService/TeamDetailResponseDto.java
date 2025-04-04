package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TeamDetailResponseDto", description = "Detailed info about a team including manager and players")
public class TeamDetailResponseDto {

    @Schema(description = "ID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "Budget of the team", example = "1200000.0")
    private Float budget;

    @Schema(description = "League the team participates in")
    private LeagueWithoutTeamsDto league;

    @Schema(description = "Manager of the team (can be null)")
    private ManagerShortDto manager;

    @Schema(description = "List of players in the team")
    private List<PlayerShortDto> players;
}