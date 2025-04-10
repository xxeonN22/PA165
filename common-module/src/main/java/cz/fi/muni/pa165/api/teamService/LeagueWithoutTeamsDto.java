package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "LeagueShortDto", description = "Basic information about the league")
public class LeagueWithoutTeamsDto {

    @Schema(description = "ID of the league", example = "1")
    private Long id;

    @Schema(description = "Name of the league", example = "NHL")
    private String name;

    @Schema(description = "Country of the league", example = "United States of America")
    private String country;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof LeagueWithoutTeamsDto that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getCountry(), that.getCountry());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getCountry());
    }
}