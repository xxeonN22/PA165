package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "GameResultDto", description = "Enumeration of possible match results")
public enum GameResultDto {
    TEAM_ONE_WINS,
    TEAM_TWO_WINS,
    DRAW,
    NO_RESULT
}