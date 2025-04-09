package cz.fi.muni.pa165.api.gameService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(name = "ScheduleMatchRequestDto", description = "Request for scheduling a match")
public class ScheduleMatchRequestDto {

    @NotNull(message = "First team ID is required")
    @Schema(description = "ID of the match", example = "1")
    private Long teamOneId;

    @NotNull(message = "Second team ID is required")
    @Schema(description = "ID of the first team", example = "1")
    private Long teamTwoId;

    @NotNull(message = "Start time is required")
    @Schema(description = "Start time of the match", example = "2023-10-01T15:00:00")
    @Future
    private LocalDateTime startTime;

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league", example = "1")
    private Long leagueId;
}
