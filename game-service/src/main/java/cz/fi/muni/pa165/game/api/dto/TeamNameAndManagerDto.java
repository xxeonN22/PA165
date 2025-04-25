package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(description = "Team summary including name and manager info")
public class TeamNameAndManagerDto {

    @Schema(description = "Name of the team", example = "HC Kometa Brno")
    private String name;

    @Schema(description = "Manager of the team")
    private ManagerNameDto manager;
}