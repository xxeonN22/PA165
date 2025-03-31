package cz.fi.muni.pa165.player.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PlayerPositionDto", description = "Possible player positions")
public enum PlayerPositionDto {
    GOALKEEPER,
    DEFENDER,
    FORWARD,
    CENTER
}