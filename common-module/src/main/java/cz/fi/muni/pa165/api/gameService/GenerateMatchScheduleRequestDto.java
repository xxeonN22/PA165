package cz.fi.muni.pa165.api.gameService;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GenerateMatchScheduleRequestDto {

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league", example = "1")
    private Long leagueId;

    @NotNull(message = "Season ID is required")
    @Schema(description = "ID of the season", example = "2026")
    private Integer seasonYear;
}
