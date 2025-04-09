package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TeamPlayersStatsResponseDto", description = "DTO containing team's ID, name and simplified stats for its players")
public class TeamPlayersStatsResponseDto {

    @Schema(description = "ID of the team", example = "1")
    private Long teamId;

    @Schema(description = "List of simplified player stats")
    private List<PlayerWithStatsOnlyResponseDto> players;
}