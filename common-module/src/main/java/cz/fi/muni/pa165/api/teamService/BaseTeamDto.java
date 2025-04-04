package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@Schema(name = "BaseTeamDto", description = "Basic team structure with ID, name, and budget")
public class BaseTeamDto {

    @Schema(description = "ID of the team", example = "d290f1ee...")
    private UUID id;

    @Schema(description = "Name of the team", example = "HC Košice")
    private String name;

    @Schema(description = "Budget of the team", example = "1200000.0")
    private Float budget;
}