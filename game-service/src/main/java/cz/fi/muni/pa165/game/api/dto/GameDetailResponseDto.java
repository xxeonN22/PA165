package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(description = "Detailed response of a game with minimal nested info")
public class GameDetailResponseDto {

    @Schema(description = "Unique game identifier", example = "1")
    private Long id;

    @Schema(description = "Season year of the game", example = "2025")
    private int seasonYear;

    @Schema(description = "Date and time of the game", example = "2025-04-15T18:00:00")
    private LocalDateTime date;

    @Schema(description = "Result of the game")
    private ResultDto result;

    @Schema(description = "League where the game was played")
    private LeagueWithoutTeamsAndIdDto league;

    @Schema(description = "First team participating")
    private TeamNameAndManagerDto firstTeam;

    @Schema(description = "Second team participating")
    private TeamNameAndManagerDto secondTeam;
}