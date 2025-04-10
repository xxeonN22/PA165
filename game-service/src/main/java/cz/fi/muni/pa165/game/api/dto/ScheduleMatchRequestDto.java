package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ScheduleMatchRequestDto", description = "DTO for scheduling a match between two teams")
public class ScheduleMatchRequestDto {

    @NotNull(message = "First team ID is required")
    @Schema(description = "ID of the first team", example = "1")
    private Long firstTeamId;

    @NotNull(message = "Second team ID is required")
    @Schema(description = "ID of the second team", example = "2")
    private Long secondTeamId;

    @NotNull(message = "Scheduled time is required")
    @Schema(description = "Date and time of the scheduled match", example = "2025-04-01T15:30:00")
    private LocalDateTime scheduledTime;

    @Schema(description = "Optional league ID", example = "3")
    private Long leagueId;

    @Schema(description = "Optional season year", example = "2025")
    private Integer seasonYear;
}