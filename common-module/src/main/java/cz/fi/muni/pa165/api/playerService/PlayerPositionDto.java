package cz.fi.muni.pa165.api.playerService;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PlayerPositionDto", description = "Possible player positions")
public enum PlayerPositionDto {
    GOALKEEPER,
    DEFENDER,
    FORWARD,
    CENTER
}