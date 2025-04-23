package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ScheduleRequestDto", description = "DTO representing a schedule for a league in a given season")
public class ScheduleRequestDto {

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league", example = "1")
    private Long leagueId;

    @Min(value = 1900, message = "Season year must be realistic")
    @Max(value = 2100, message = "Season year must be realistic")
    @Schema(description = "Year of the season", example = "2025")
    private int seasonYear;
}