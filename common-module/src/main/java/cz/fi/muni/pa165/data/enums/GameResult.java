package cz.fi.muni.pa165.data.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of game result", example = "TEAM_ONE_WINS", allowableValues = {"TEAM_ONE_WINS", "TEAM_TWO_WINS", "DRAW", "NO_RESULT"})
public enum GameResult {
    TEAM_ONE_WINS,
    TEAM_TWO_WINS,
    DRAW,
    NO_RESULT,
}
