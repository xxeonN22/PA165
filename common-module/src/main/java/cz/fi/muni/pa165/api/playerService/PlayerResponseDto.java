package cz.fi.muni.pa165.api.playerService;

import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Schema(name = "PlayerResponseDto", description = "DTO representing a player in a team")
public class PlayerResponseDto {

    @NotNull(message = "Player ID is required")
    @Schema(description = "ID of the player", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID id;

    @NotBlank(message = "First name is required")
    @Schema(description = "Player's first name", example = "Samuel")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Schema(description = "Player's last name", example = "Tuka")
    private String lastName;

    @Valid
    @Schema(description = "Team the player belongs to (nullable for free agents)")
    private TeamSimpleResponseDto team;

    @NotNull(message = "Market value is required")
    @PositiveOrZero(message = "Market value must be zero or positive")
    @Schema(description = "Estimated market value in EUR", example = "500000.0")
    private Float marketValue;

    @NotNull(message = "Player position is required")
    @Schema(description = "Position of the player on the field", example = "FORWARD")
    private PlayerPosition position;

    @Min(value = 1, message = "Strength must be at least 1")
    @Max(value = 100, message = "Strength must be at most 100")
    @Schema(description = "Player strength from 1 to 100", example = "85")
    private int strength;

    @Override
    public String toString() {
        return "PlayerDto{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", team=" + (team != null ? team.getName() : "null") +
                ", marketValue=" + marketValue +
                ", position=" + position +
                ", strength=" + strength +
                '}';
    }
}