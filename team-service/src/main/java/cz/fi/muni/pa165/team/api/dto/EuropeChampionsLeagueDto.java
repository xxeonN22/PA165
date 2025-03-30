package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@Schema(name = "EuropeChampionsLeagueDto", description = "DTO representing a European hockey league")
public class EuropeChampionsLeagueDto {

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the europe champions league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public List<TeamSimpleResponseDto> getTeams() {
        return teams;
    }

    public void setTeams(List<TeamSimpleResponseDto> teams) {
        this.teams = teams;
    }

    @Override
    public String toString() {
        return "EuropeChampionsLeagueDto{" +
                "name='" + name + '\'' +
                ", country='" + country + '\'' +
                ", teams=" + (teams != null ? teams.size() : "null") +
                '}';
    }
}
