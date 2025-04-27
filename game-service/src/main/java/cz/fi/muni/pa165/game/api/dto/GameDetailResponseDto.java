package cz.fi.muni.pa165.game.api.dto;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(description = "Detailed response of a game with minimal nested info")
public class GameDetailResponseDto extends ReferenceEntityDto {

    @Schema(description = "Season year of the game", example = "2025")
    private int seasonYear;

    @Schema(description = "Date and time of the game", example = "2025-04-15T18:00:00")
    private LocalDateTime date;

    @Schema(description = "Result of the game")
    private ResultDto result;

    @Schema(description = "League where the game was played")
    private Long leagueId;

    @Schema(description = "First team participating")
    private Long firstTeamId;

    @Schema(description = "Second team participating")
    private Long secondTeamId;
}