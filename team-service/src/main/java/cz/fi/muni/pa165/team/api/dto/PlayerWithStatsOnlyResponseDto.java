package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(name = "PlayerWithStatsOnlyResponseDto", description = "DTO containing only player's ID and strength")
public class PlayerWithStatsOnlyResponseDto {

    @NotNull(message = "Player ID is required")
    @Schema(description = "ID of the player", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @Min(value = 1, message = "Strength must be at least 1")
    @Max(value = 100, message = "Strength must be at most 100")
    @Schema(description = "Strength value between 1 and 100", example = "85")
    private int strength;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

    @Override
    public String toString() {
        return "PlayerWithStatsOnlyDto{" +
                "id=" + id +
                ", strength=" + strength +
                '}';
    }
}
