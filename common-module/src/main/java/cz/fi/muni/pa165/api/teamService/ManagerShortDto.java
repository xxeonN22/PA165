package cz.fi.muni.pa165.api.teamService;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ManagerShortDto", description = "Basic information about the team's manager")
public class ManagerShortDto {

    @Schema(description = "ID of the manager", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Schema(description = "First name of the manager", example = "Samuel")
    private String firstName;

    @Schema(description = "Last name of the manager", example = "Tuka")
    private String lastName;
}