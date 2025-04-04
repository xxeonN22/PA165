package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TeamDto", description = "Full team info including league, manager and players")
public class TeamDto {

    @Schema(description = "Basic information about the team (ID, name, budget)")
    private BaseTeamDto team;

    @Schema(description = "League where the team plays")
    private LeagueWithoutTeamsDto league;

    @Schema(description = "Manager assigned to the team")
    private ManagerShortDto manager;

    @Schema(description = "List of players in the team")
    private List<PlayerShortDto> players;
}