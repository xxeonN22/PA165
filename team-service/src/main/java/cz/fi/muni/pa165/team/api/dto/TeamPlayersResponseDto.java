package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(name = "TeamPlayersResponseDto", description = "Response DTO containing team info and list of its players")
public class TeamPlayersResponseDto {

    @Schema(description = "UUID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "List of players in the team")
    private List<PlayerDto> players;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<PlayerDto> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerDto> players) {
        this.players = players;
    }

    @Override
    public String toString() {
        return "TeamPlayersResponseDto{" +
                "teamId=" + teamId +
                ", name='" + name + '\'' +
                ", players=" + (players != null ? players.size() : "null") +
                '}';
    }
}
