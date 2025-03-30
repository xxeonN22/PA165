package cz.fi.muni.pa165.team.data.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Type of player position", example = "GOALKEEPER", allowableValues = {"GOALKEEPER", "DEFENDER", "FORWARD", "CENTER"})
public enum PlayerPosition {
    GOALKEEPER,
    DEFENDER,
    FORWARD,
    CENTER
}