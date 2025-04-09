package cz.fi.muni.pa165.api.teamService;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "PlayerShortDto", description = "Basic player information without team details")
public class PlayerShortDto {

    @Schema(description = "ID of the player", example = "1")
    private Long id;

    @Schema(description = "First name of the player", example = "Samuel")
    private String firstName;

    @Schema(description = "Last name of the player", example = "Tuka")
    private String lastName;

    @Schema(description = "Market value of the player", example = "500000")
    private Integer marketValue;

    @Schema(description = "Position of the player", example = "FORWARD")
    private PlayerPosition position;

    @Schema(description = "Strength rating of the player", example = "85")
    private Integer strength;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PlayerShortDto that)) return false;
        return Objects.equals(getFirstName(), that.getFirstName()) && Objects.equals(getLastName(), that.getLastName()) && Objects.equals(getMarketValue(), that.getMarketValue()) && Objects.equals(getStrength(), that.getStrength());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFirstName(), getLastName(), getMarketValue(), getStrength());
    }
}