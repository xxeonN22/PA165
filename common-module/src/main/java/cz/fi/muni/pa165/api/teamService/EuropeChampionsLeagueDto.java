package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "EuropeChampionsLeagueDto", description = "DTO representing a European hockey league")
public class EuropeChampionsLeagueDto {

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the europe champions league", example = "1")
    private Long id;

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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EuropeChampionsLeagueDto that)) return false;
        return Objects.equals(getName(), that.getName()) && Objects.equals(getCountry(), that.getCountry());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getCountry());
    }
}