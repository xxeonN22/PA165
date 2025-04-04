package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TeamWithLeagueAndManagerDto", description = "Team with league and manager info")
public class TeamWithLeagueAndManagerDto {

    @Schema(description = "Basic information about the team (ID, name, budget)")
    private BaseTeamDto team;

    @Schema(description = "League where the team plays")
    private LeagueWithoutTeamsDto league;

    @Schema(description = "Manager assigned to the team")
    private ManagerShortDto manager;
}