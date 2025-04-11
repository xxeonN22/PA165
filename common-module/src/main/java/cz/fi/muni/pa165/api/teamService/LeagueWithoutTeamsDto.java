package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "LeagueShortDto", description = "Basic information about the league")
public class LeagueWithoutTeamsDto extends ReferenceEntityDto {

    @Schema(description = "Name of the league", example = "NHL")
    private String name;

    @Schema(description = "Country of the league", example = "United States of America")
    private String country;

    public boolean equals(Object o) {
        if (!(o instanceof LeagueWithoutTeamsDto that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getCountry(), that.getCountry());
    }

    public int hashCode() {
        return Objects.hash(getName(), getCountry());
    }
}