package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "TeamsFromLeagueResponseDto", description = "Response DTO with all teams from a given league")
public class TeamsFromLeagueResponseDto {

    @Schema(description = "List of teams in the league")
    private List<TeamDto> teams;

    public List<TeamDto> getTeams() {
        return teams;
    }

    public void setTeams(List<TeamDto> teams) {
        this.teams = teams;
    }

    @Override
    public String toString() {
        return "TeamsFromLeagueResponseDto{" +
                "teams=" + (teams != null ? teams.size() : "null") +
                '}';
    }
}
