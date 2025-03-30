package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(name = "AssignManagerTeamResponseDto", description = "Response DTO after assigning a manager to a team")
public class AssignManagerTeamResponseDto {

    @Schema(description = "Name of the team", example = "HC Košice")
    private String teamName;

    @Schema(description = "Name of the league", example = "Tipsport Extraliga")
    private String leagueName;

    @Schema(description = "Manager's first name", example = "Ján")
    private String managerFirstName;

    @Schema(description = "Manager's last name", example = "Mrkvička")
    private String managerLastName;

    @Override
    public String toString() {
        return "AssignManagerResponseDto{" +
                "teamName='" + teamName + '\'' +
                ", leagueName='" + leagueName + '\'' +
                ", managerFirstName='" + managerFirstName + '\'' +
                ", managerLastName='" + managerLastName + '\'' +
                '}';
    }
}
