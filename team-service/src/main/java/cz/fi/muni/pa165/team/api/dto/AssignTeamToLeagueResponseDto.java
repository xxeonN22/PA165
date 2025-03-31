package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "AssignTeamToLeagueResponseDto", description = "Response DTO after assigning a team to a league")
public class AssignTeamToLeagueResponseDto {

    @Schema(description = "Name of the team", example = "HC Košice")
    private String teamName;

    @Schema(description = "Name of the league", example = "Tipsport Extraliga")
    private String leagueName;
}