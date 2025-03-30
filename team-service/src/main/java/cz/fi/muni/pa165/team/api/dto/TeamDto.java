package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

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
    private List<PlayerDto> players;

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

    public Float getBudget() {
        return budget;
    }

    public void setBudget(Float budget) {
        this.budget = budget;
    }

    public EuropeChampionsLeagueDto getLeague() {
        return league;
    }

    public void setLeague(EuropeChampionsLeagueDto league) {
        this.league = league;
    }

    public ManagerDto getManager() {
        return manager;
    }

    public void setManager(ManagerDto manager) {
        this.manager = manager;
    }

    public List<PlayerDto> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerDto> players) {
        this.players = players;
    }

    @Override
    public String toString() {
        return "TeamDto{" +
                "name='" + name + '\'' +
                ", budget=" + budget +
                ", league=" + league +
                ", manager=" + (manager != null ? manager : "null") +
                ", players=" + (players != null ? players.size() : "null") +
                '}';
    }
}