package cz.fi.muni.pa165.team.api.dto;

import cz.fi.muni.pa165.team.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.UUID;

@Schema(name = "PlayerDto", description = "DTO representing a player in a team")
public class PlayerDto {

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public TeamSimpleResponseDto getTeam() {
        return team;
    }

    public void setTeam(TeamSimpleResponseDto team) {
        this.team = team;
    }

    public Float getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(Float marketValue) {
        this.marketValue = marketValue;
    }

    public PlayerPosition getPosition() {
        return position;
    }

    public void setPosition(PlayerPosition position) {
        this.position = position;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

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
