package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(name = "TeamPlayersStatsResponseDto", description = "DTO containing team's ID, name and simplified stats for its players")
public class TeamPlayersStatsResponseDto {

    @Schema(description = "UUID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;

    @Schema(description = "List of simplified player stats")
    private List<PlayerWithStatsOnlyResponseDto> players;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public List<PlayerWithStatsOnlyResponseDto> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerWithStatsOnlyResponseDto> players) {
        this.players = players;
    }

    @Override
    public String toString() {
        return "TeamPlayersStatsDto{" +
                "teamId=" + teamId +
                ", players=" + (players != null ? players.size() : "null") +
                '}';
    }
}
