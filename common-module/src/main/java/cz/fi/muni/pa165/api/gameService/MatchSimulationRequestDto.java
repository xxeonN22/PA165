package cz.fi.muni.pa165.api.gameService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class MatchSimulationRequestDto {

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamOneId;

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamTwoId;
}
