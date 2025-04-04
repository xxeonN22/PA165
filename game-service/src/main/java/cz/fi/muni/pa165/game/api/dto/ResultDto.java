package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ResultDto", description = "DTO representing the result of a game")
public class ResultDto {

    @Min(value = 0, message = "First team score must be zero or more")
    @Schema(description = "Score of the first team", example = "2")
    private int firstTeamScore;

    @Min(value = 0, message = "Second team score must be zero or more")
    @Schema(description = "Score of the second team", example = "1")
    private int secondTeamScore;

    @NotNull(message = "Game result is required")
    @Schema(description = "Result of the match", example = "TEAM_ONE_WINS")
    private GameResultDto result;
}