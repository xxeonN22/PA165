package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Schema(name = "TeamSimpleResponseDto", description = "Lightweight summary of a hockey team without nested references")
public class TeamSimpleResponseDto {

    @Schema(description = "ID of the team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "Budget of the team", example = "1200000.0")
    private Float budget;

    @Override
    public String toString() {
        return "TeamSummaryDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", budget=" + budget +
                '}';
    }
}

