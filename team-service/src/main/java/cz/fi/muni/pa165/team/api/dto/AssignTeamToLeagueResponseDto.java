package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AssignTeamToLeagueResponseDto", description = "Response DTO after assigning a team to a league")
public class AssignTeamToLeagueResponseDto {

    @Schema(description = "Name of the team", example = "HC Košice")
    private String teamName;

    @Schema(description = "Name of the league", example = "Tipsport Extraliga")
    private String leagueName;

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getLeagueName() {
        return leagueName;
    }

    public void setLeagueName(String leagueName) {
        this.leagueName = leagueName;
    }

    @Override
    public String toString() {
        return "AssignTeamToLeagueResponseDto{" +
                "teamName='" + teamName + '\'' +
                ", leagueName='" + leagueName + '\'' +
                '}';
    }
}
