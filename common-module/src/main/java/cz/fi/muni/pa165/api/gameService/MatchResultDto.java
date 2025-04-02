package cz.fi.muni.pa165.api.gameService;

import cz.fi.muni.pa165.api.commonDto.BaseEntityDto;
import cz.fi.muni.pa165.data.enums.GameResult;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class MatchResultDto {

    @NotNull
    @Schema(description = "ID of the match result", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @NotNull
    @Schema(description = "ID of first team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamOneId;

    @NotNull
    @Schema(description = "ID of second team", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamTwoId;

    @NotNull
    @Schema(description = "ID of the match", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private Integer teamOneScore;

    @NotNull
    @Schema(description = "ID of the match", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private Integer teamTwoScore;

    @NotNull
    @Schema(description = "Result of the match", example = "FIRST_TEAM")
    private GameResult result;
    }
