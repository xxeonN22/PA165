package cz.fi.muni.pa165.api.gameService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Schema(name = "ScheduleMatchRequestDto", description = "Request for scheduling a match")
public class ScheduleMatchRequestDto {

    @NotNull(message = "First team ID is required")
    @Schema(description = "ID of the match", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamOneId;

    @NotNull(message = "Second team ID is required")
    @Schema(description = "ID of the first team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamTwoId;

    @NotNull(message = "League ID is required")
    @Schema(description = "Start time of the match", example = "2023-10-01T15:00:00")
    @Future
    private LocalDateTime startTime;

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID leagueId;

    @Schema(description = "ID of the match", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private String Location;
}
