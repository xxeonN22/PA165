package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "TeamDetailResponseDto", description = "Detailed info about a team including manager and players")
public class TeamDetailResponseDto extends ReferenceEntityDto {

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "Budget of the team", example = "1200000.0")
    private BigDecimal budget;

    @Schema(description = "League the team participates in")
    private LeagueWithoutTeamsDto league;

    @Schema(description = "Manager of the team (can be null)")
    private ManagerShortDto manager;

    @Schema(description = "List of players in the team")
    private List<PlayerShortDto> players;

    public boolean equals(Object o) {
        if (!(o instanceof TeamDetailResponseDto that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getLeague(), that.getLeague()) && Objects.equals(getManager(), that.getManager());
    }

    public int hashCode() {
        return Objects.hash(getName(), getLeague(), getManager());
    }
}