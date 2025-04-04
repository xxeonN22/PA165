package cz.fi.muni.pa165.game.api.dto;

import cz.fi.muni.pa165.api.teamService.LeagueWithoutTeamsDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ScheduleResponseDto", description = "Response after generating a schedule")
public class ScheduleResponseDto {

    @Schema(description = "League for which the schedule is created")
    private LeagueWithoutTeamsDto league;

    @Schema(description = "Year of the season", example = "2025")
    private int seasonYear;

    @Schema(description = "List of scheduled games")
    private List<GameDetailResponseDto> games;
}