package cz.fi.muni.pa165.api.gameService;

import cz.fi.muni.pa165.data.enums.GameResult;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchResultDto {

    @NotNull
    @Schema(description = "ID of the match result", example = "1")
    private Long id;

    @NotNull
    @Schema(description = "ID of the match", example = "1")
    private Integer teamOneScore;

    @NotNull
    @Schema(description = "ID of the match", example = "1")
    private Integer teamTwoScore;

    @NotNull
    @Schema(description = "Result of the match", example = "FIRST_TEAM")
    private GameResult result;
    }
