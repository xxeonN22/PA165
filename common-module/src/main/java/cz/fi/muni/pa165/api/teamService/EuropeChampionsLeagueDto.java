package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "EuropeChampionsLeagueDto", description = "DTO representing a European hockey league")
public class EuropeChampionsLeagueDto extends ReferenceEntityDto {

    @NotBlank(message = "League name is required")
    @Schema(description = "Name of the league", example = "Tipsport Extraliga")
    private String name;

    @NotBlank(message = "Country is required")
    @Schema(description = "Country where the league is based", example = "Slovensko")
    private String country;

    @Valid
    @NotNull(message = "List of teams must not be null")
    @Schema(description = "List of teams participating in this league (can be empty)")
    private List<TeamSimpleResponseDto> teams;

    public boolean equals(Object o) {
        if (!(o instanceof EuropeChampionsLeagueDto that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getCountry(), that.getCountry());
    }

    public int hashCode() {
        return Objects.hash(getName(), getCountry());
    }
}