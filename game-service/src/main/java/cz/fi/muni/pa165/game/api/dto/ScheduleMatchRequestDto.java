package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ScheduleMatchRequestDto", description = "DTO for scheduling a match between two teams")
public class ScheduleMatchRequestDto {

    @NotNull(message = "First team ID is required")
    @Schema(description = "UUID of the first team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID firstTeamId;

    @NotNull(message = "Second team ID is required")
    @Schema(description = "UUID of the second team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID secondTeamId;

    @NotNull(message = "Scheduled time is required")
    @Schema(description = "Date and time of the scheduled match", example = "2025-04-01T15:30:00")
    private LocalDateTime scheduledTime;

    @Schema(description = "Optional league ID", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID leagueId;

    @Schema(description = "Optional season year", example = "2025")
    private Integer seasonYear;
}