package cz.fi.muni.pa165.team.api.dto;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Schema(name = "TeamPlayersResponseDto", description = "Response DTO containing team info and list of its players")
public class TeamPlayersResponseDto {

    @Schema(description = "UUID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "List of players in the team")
    private List<PlayerResponseDto> players;

    @Override
    public String toString() {
        return "TeamPlayersResponseDto{" +
                "teamId=" + teamId +
                ", name='" + name + '\'' +
                ", players=" + (players != null ? players.size() : "null") +
                '}';
    }
}
