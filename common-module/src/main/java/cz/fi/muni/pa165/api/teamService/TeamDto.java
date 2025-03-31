package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TeamDto", description = "DTO representing a hockey team")
public class TeamDto {

    @NotNull(message = "Team ID is required")
    @Schema(description = "ID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @NotBlank(message = "Team name is required")
    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @NotNull(message = "Budget is required")
    @Schema(description = "Budget of the team", example = "1200000.0")
    private Float budget;

    @Valid
    @NotNull(message = "League is required")
    @Schema(description = "League the team participates in")
    private EuropeChampionsLeagueDto league;

    @Valid
    @Schema(description = "Manager of the team (can be null)")
    private ManagerDto manager;

    @Valid
    @NotNull(message = "List of players must not be null")
    @Schema(description = "List of players in the team (can be empty)")
    private List<PlayerResponseDto> players;
}