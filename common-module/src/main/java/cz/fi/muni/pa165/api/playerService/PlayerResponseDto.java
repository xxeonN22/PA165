package cz.fi.muni.pa165.api.playerService;

import cz.fi.muni.pa165.api.commonDto.ReferenceEntityDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Schema(name = "PlayerResponseDto", description = "DTO representing a player in a team")
public class PlayerResponseDto extends ReferenceEntityDto {

    @Schema(description = "Player's first name", example = "Samuel")
    private String firstName;

    @Schema(description = "Player's last name", example = "Tuka")
    private String lastName;

    @Schema(description = "Team the player belongs to (nullable for free agents)")
    private TeamSimpleResponseDto team;

    @Schema(description = "Estimated market value in EUR", example = "500000.0")
    private BigDecimal marketValue;

    @Schema(description = "Position of the player on the field", example = "FORWARD")
    private PlayerPosition position;

    @Schema(description = "Player strength from 1 to 100", example = "85")
    private int strength;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PlayerResponseDto that)) return false;
        return Objects.equals(getFirstName(), that.getFirstName()) && Objects.equals(getLastName(), that.getLastName()) && Objects.equals(getTeam(), that.getTeam()) && Objects.equals(getMarketValue(), that.getMarketValue()) && getPosition() == that.getPosition();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFirstName(), getLastName(), getTeam(), getMarketValue(), getPosition());
    }
}