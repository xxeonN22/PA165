package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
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
@Schema(name = "TeamPlayersStatsResponseDto", description = "DTO containing team's ID, name and simplified stats for its players")
public class TeamPlayersStatsResponseDto {

    @Schema(description = "UUID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;

    @Schema(description = "List of simplified player stats")
    private List<PlayerWithStatsOnlyResponseDto> players;
}